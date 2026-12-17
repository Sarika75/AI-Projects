package com.example.dispute.service;

import com.example.dispute.model.Account;
import com.example.dispute.model.Card;
import com.example.dispute.model.CardStatus;
import com.example.dispute.model.Dispute;
import com.example.dispute.model.DisputeEvent;
import com.example.dispute.model.DisputeEventType;
import com.example.dispute.model.Transaction;
import com.example.dispute.repository.CardRepository;
import com.example.dispute.repository.DisputeEventRepository;
import com.example.dispute.repository.DisputeRepository;
import com.example.dispute.repository.TransactionRepository;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DisputeTools {

    private final DisputeRepository disputeRepository;
    private final DisputeEventRepository eventRepository;
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;

    @Tool("Returns the full details of a dispute: reason, customer statement, status, and the disputed transaction including amount, merchant, channel, card-present flag, plus the internal account id and card id needed by other tools.")
    @Transactional(readOnly = true)
    public String getDisputeDetails(Long disputeId) {
        Dispute d = disputeRepository.findWithDetailsById(disputeId)
                .orElseThrow(() -> new IllegalArgumentException("Dispute not found: " + disputeId));
        Transaction t = d.getTransaction();
        Account a = t.getAccount();
        String cardInfo = t.getCard() != null
                ? "id %d, %s (%s, status %s)".formatted(t.getCard().getId(), t.getCard().getMaskedNumber(), t.getCard().getNetwork(), t.getCard().getStatus())
                : "none";
        return """
                Dispute #%d
                - reason: %s
                - status: %s
                - customer statement: %s
                - filed at: %s
                Transaction:
                - id: %d, amount: %s %s, at: %s
                - merchant: %s (category: %s, country: %s)
                - channel: %s, card present: %s, txn status: %s
                - card used: %s
                Account: id %d, number %s (%s), balance %s
                Customer: %s (username %s)
                """.formatted(
                d.getId(), d.getReason(), d.getStatus(),
                d.getCustomerStatement() == null ? "none" : d.getCustomerStatement(),
                d.getCreatedAt(),
                t.getId(), t.getAmount(), t.getCurrency(), t.getTimestamp(),
                t.getMerchantName(), t.getMerchantCategory(), t.getMerchantCountry(),
                t.getChannel(), t.isCardPresent(), t.getStatus(),
                cardInfo,
                a.getId(), a.getAccountNumber(), a.getType(), a.getBalance(),
                d.getRaisedBy().getFullName(), d.getRaisedBy().getUsername());
    }

    @Tool("Returns up to 20 most recent transactions on the given internal account id within the last N days, for velocity and pattern analysis.")
    @Transactional(readOnly = true)
    public String getRecentTransactions(Long accountId, int days) {
        Account account = new Account();
        account.setId(accountId);
        List<Transaction> txns = transactionRepository
                .findByAccountAndTimestampAfterOrderByTimestampDesc(account, LocalDateTime.now().minusDays(days));
        if (txns.isEmpty()) {
            return "No transactions in the last " + days + " days.";
        }
        StringBuilder sb = new StringBuilder(txns.size() + " transactions in last " + days + " days:\n");
        txns.stream().limit(20).forEach(t -> sb.append(
                "- %s | %s %s | %s (%s, %s) | %s | cardPresent=%s | %s\n".formatted(
                        t.getTimestamp().toLocalDate(), t.getAmount(), t.getCurrency(),
                        t.getMerchantName(), t.getMerchantCategory(), t.getMerchantCountry(),
                        t.getChannel(), t.isCardPresent(), t.getStatus())));
        return sb.toString();
    }

    @Tool("Returns the customer's previously filed disputes with their statuses, to detect repeat claims or friendly-fraud patterns.")
    @Transactional(readOnly = true)
    public String getCustomerDisputeHistory(String username) {
        List<Dispute> history = disputeRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(d -> d.getRaisedBy().getUsername().equals(username))
                .toList();
        if (history.isEmpty()) {
            return "Customer has no prior disputes.";
        }
        StringBuilder sb = new StringBuilder(history.size() + " prior disputes:\n");
        history.forEach(d -> sb.append("- Dispute #%d | %s | %s | %s | reason=%s | risk=%s\n".formatted(
                d.getId(), d.getCreatedAt().toLocalDate(),
                d.getTransaction().getMerchantName(),
                d.getStatus(), d.getReason(),
                d.getRiskScore() == null ? "n/a" : d.getRiskScore())));
        return sb.toString();
    }

    @Tool("Blocks the card used for the disputed transaction to stop further fraudulent charges. Only call when fraud is very likely.")
    @Transactional
    public String blockCard(Long cardId, String reason) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found: " + cardId));
        if (card.getStatus() == CardStatus.BLOCKED) {
            return "Card " + card.getMaskedNumber() + " is already blocked.";
        }
        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
        return "Card " + card.getMaskedNumber() + " blocked. Reason: " + reason;
    }

    @Tool("Issues a provisional credit to the customer for the disputed amount while the investigation proceeds.")
    @Transactional
    public String issueProvisionalCredit(Long disputeId) {
        Dispute d = disputeRepository.findWithDetailsById(disputeId)
                .orElseThrow(() -> new IllegalArgumentException("Dispute not found: " + disputeId));
        if (d.isProvisionalCreditIssued()) {
            return "Provisional credit was already issued for dispute #" + disputeId;
        }
        Transaction t = d.getTransaction();
        Account account = t.getAccount();
        BigDecimal amount = t.getAmount();
        account.setBalance(account.getBalance().add(amount));
        d.setProvisionalCreditIssued(true);
        disputeRepository.save(d);
        log(d, "AI_AGENT", DisputeEventType.ACTION,
                "Provisional credit of %s %s issued by AI triage agent.".formatted(amount, t.getCurrency()));
        return "Provisional credit of " + amount + " " + t.getCurrency() + " issued for dispute #" + disputeId;
    }

    @Tool("Records an audit note on the dispute timeline.")
    @Transactional
    public String addAuditNote(Long disputeId, String note) {
        Dispute d = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new IllegalArgumentException("Dispute not found: " + disputeId));
        log(d, "AI_AGENT", DisputeEventType.NOTE, note);
        return "Note recorded on dispute #" + disputeId;
    }

    private void log(Dispute dispute, String actor, DisputeEventType type, String message) {
        DisputeEvent event = new DisputeEvent();
        event.setDispute(dispute);
        event.setActor(actor);
        event.setEventType(type);
        event.setMessage(message);
        eventRepository.save(event);
    }
}
