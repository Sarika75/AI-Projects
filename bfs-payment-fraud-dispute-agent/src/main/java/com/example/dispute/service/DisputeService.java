package com.example.dispute.service;

import com.example.dispute.ai.DisputeTriageAgent;
import com.example.dispute.ai.TriageResult;
import com.example.dispute.model.AppUser;
import com.example.dispute.model.Dispute;
import com.example.dispute.model.DisputeEvent;
import com.example.dispute.model.DisputeEventType;
import com.example.dispute.model.DisputeReason;
import com.example.dispute.model.DisputeStatus;
import com.example.dispute.model.RecommendedAction;
import com.example.dispute.model.Transaction;
import com.example.dispute.model.TransactionStatus;
import com.example.dispute.repository.DisputeEventRepository;
import com.example.dispute.repository.DisputeRepository;
import com.example.dispute.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisputeService {

    private final DisputeRepository disputeRepository;
    private final DisputeEventRepository eventRepository;
    private final TransactionRepository transactionRepository;
    private final DisputeTriageAgent triageAgent;

    @Transactional
    public Dispute raiseDispute(AppUser customer, Long transactionId,
                                DisputeReason reason, String statement) {
        Transaction txn = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        if (!txn.getAccount().getOwner().getId().equals(customer.getId())) {
            throw new SecurityException("Transaction does not belong to this customer");
        }
        if (txn.getStatus() != TransactionStatus.POSTED) {
            throw new IllegalStateException("Only posted transactions can be disputed");
        }
        var existing = disputeRepository.findFirstByTransactionAndStatusNotIn(txn,
                List.of(DisputeStatus.APPROVED, DisputeStatus.REJECTED, DisputeStatus.RESOLVED));
        if (existing.isPresent()) {
            throw new IllegalStateException(
                    "This transaction already has an open dispute (#" + existing.get().getId() + ")");
        }

        Dispute dispute = new Dispute();
        dispute.setTransaction(txn);
        dispute.setRaisedBy(customer);
        dispute.setReason(reason);
        dispute.setCustomerStatement(statement);
        dispute.setStatus(DisputeStatus.SUBMITTED);
        disputeRepository.save(dispute);
        log(dispute, customer.getUsername(), DisputeEventType.CREATED,
                "Dispute raised: " + reason);
        return dispute;
    }

    @Transactional
    public TriageResult runTriage(Long disputeId) {
        try {
            TriageResult result = triageAgent.triage(disputeId);
            Dispute dispute = disputeRepository.findById(disputeId).orElseThrow();
            dispute.setFraudCategory(result.fraudCategory());
            dispute.setRiskScore(result.riskScore());
            dispute.setRecommendedAction(result.recommendedAction());
            dispute.setAiRationale(result.rationale());
            dispute.setAiCustomerMessage(result.customerMessage());
            dispute.setStatus(dispute.isProvisionalCreditIssued()
                    ? DisputeStatus.PROVISIONAL_CREDIT_ISSUED
                    : DisputeStatus.AI_TRIAGED);
            dispute.setUpdatedAt(LocalDateTime.now());
            disputeRepository.save(dispute);
            log(dispute, "AI_AGENT", DisputeEventType.AI_TRIAGE,
                    "AI triage: category=%s, risk=%d, action=%s".formatted(
                            result.fraudCategory(), result.riskScore(), result.recommendedAction()));
            return result;
        } catch (Exception e) {
            log.error("AI triage failed for dispute {}", disputeId, e);
            disputeRepository.findById(disputeId).ifPresent(d ->
                    log(d, "SYSTEM", DisputeEventType.NOTE, "AI triage failed: " + e.getMessage()));
            throw new IllegalStateException("AI triage failed: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void applyAgentDecision(Long disputeId, String agentUsername,
                                   DisputeStatus decision, String note) {
        Dispute dispute = disputeRepository.findWithDetailsById(disputeId).orElseThrow();
        dispute.setStatus(decision);
        dispute.setAssignedAgent(agentUsername);
        dispute.setResolutionNote(note);
        dispute.setUpdatedAt(LocalDateTime.now());
        if (decision == DisputeStatus.APPROVED || decision == DisputeStatus.REJECTED
                || decision == DisputeStatus.RESOLVED) {
            dispute.setResolvedAt(LocalDateTime.now());
        }
        if (decision == DisputeStatus.APPROVED) {
            Transaction txn = dispute.getTransaction();
            txn.setStatus(TransactionStatus.REVERSED);
            if (!dispute.isProvisionalCreditIssued()) {
                txn.getAccount().setBalance(txn.getAccount().getBalance().add(txn.getAmount()));
                dispute.setProvisionalCreditIssued(true);
            }
        }
        disputeRepository.save(dispute);
        log(dispute, agentUsername, DisputeEventType.STATUS_CHANGE,
                "Status -> " + decision + (note != null && !note.isBlank() ? ". Note: " + note : ""));
    }

    @Transactional
    public void addNote(Long disputeId, String actor, String note) {
        Dispute dispute = disputeRepository.findById(disputeId).orElseThrow();
        log(dispute, actor, DisputeEventType.NOTE, note);
    }

    @Transactional(readOnly = true)
    public Dispute getDispute(Long id) {
        return disputeRepository.findWithDetailsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dispute not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<DisputeEvent> getTimeline(Dispute dispute) {
        return eventRepository.findByDisputeOrderByTimestampAsc(dispute);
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
