package com.example.dispute.config;

import com.example.dispute.model.Account;
import com.example.dispute.model.AccountType;
import com.example.dispute.model.AppUser;
import com.example.dispute.model.Card;
import com.example.dispute.model.Dispute;
import com.example.dispute.model.DisputeReason;
import com.example.dispute.model.Role;
import com.example.dispute.model.Transaction;
import com.example.dispute.model.TransactionChannel;
import com.example.dispute.model.TransactionStatus;
import com.example.dispute.repository.AccountRepository;
import com.example.dispute.repository.AppUserRepository;
import com.example.dispute.repository.CardRepository;
import com.example.dispute.repository.DisputeRepository;
import com.example.dispute.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final AppUserRepository userRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final DisputeRepository disputeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed-demo-data:true}")
    private boolean seedDemoData;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedDemoData || userRepository.count() > 0) {
            return;
        }

        AppUser agent = user("agent", "agent123", "Fraud Analyst", "agent@bank.example", Role.AGENT);
        AppUser alice = user("alice", "alice123", "Alice Johnson", "alice@example.com", Role.CUSTOMER);
        AppUser bob = user("bob", "bob123", "Bob Smith", "bob@example.com", Role.CUSTOMER);

        Account aliceChecking = account(alice, "CHK-1001", AccountType.CHECKING, "4250.00");
        Account aliceCredit = account(alice, "CC-2001", AccountType.CREDIT_CARD, "-312.45");
        Account bobSavings = account(bob, "SAV-3001", AccountType.SAVINGS, "18200.00");
        Account bobCredit = account(bob, "CC-3002", AccountType.CREDIT_CARD, "-85.10");

        Card aliceCard = card(aliceCredit, "**** **** **** 4421", "VISA");
        Card bobCard = card(bobCredit, "**** **** **** 8877", "MASTERCARD");
        Card aliceDebit = card(aliceChecking, "**** **** **** 1190", "VISA");

        // Normal history for Alice
        txn(aliceCredit, aliceCard, "45.20", "Whole Foods", "GROCERY", "US", TransactionChannel.POS, true, 10);
        txn(aliceCredit, aliceCard, "12.99", "Netflix", "SUBSCRIPTION", "US", TransactionChannel.ECOMMERCE, false, 9);
        txn(aliceCredit, aliceCard, "62.00", "Shell Station", "FUEL", "US", TransactionChannel.POS, true, 7);
        txn(aliceChecking, aliceDebit, "200.00", "ATM Withdrawal", "CASH", "US", TransactionChannel.ATM, true, 6);
        txn(aliceCredit, aliceCard, "89.40", "Amazon", "RETAIL", "US", TransactionChannel.ECOMMERCE, false, 4);
        // Duplicate charge - merchant error scenario
        txn(aliceCredit, aliceCard, "89.40", "Amazon", "RETAIL", "US", TransactionChannel.ECOMMERCE, false, 4);
        // Suspicious burst - foreign card-not-present transactions
        txn(aliceCredit, aliceCard, "780.00", "Electronix Plaza", "ELECTRONICS", "RU", TransactionChannel.ECOMMERCE, false, 1);
        txn(aliceCredit, aliceCard, "412.75", "CryptoMart Exchange", "CRYPTO", "NG", TransactionChannel.ECOMMERCE, false, 1);
        txn(aliceCredit, aliceCard, "1500.00", "LuxWatch Outlet", "JEWELRY", "CN", TransactionChannel.ECOMMERCE, false, 0);

        // Bob history
        txn(bobSavings, null, "5000.00", "Payroll", "SALARY", "US", TransactionChannel.ECOMMERCE, false, 15);
        txn(bobCredit, bobCard, "34.50", "Starbucks", "DINING", "US", TransactionChannel.POS, true, 3);
        txn(bobCredit, bobCard, "120.00", "Utilities Co", "UTILITIES", "US", TransactionChannel.ECOMMERCE, false, 2);

        // A pre-filed dispute so the agent queue is not empty
        Transaction suspicious = transactionRepository.findByAccountOrderByTimestampDesc(aliceCredit).stream()
                .filter(t -> t.getMerchantName().equals("LuxWatch Outlet")).findFirst().orElseThrow();
        Dispute dispute = new Dispute();
        dispute.setTransaction(suspicious);
        dispute.setRaisedBy(alice);
        dispute.setReason(DisputeReason.UNAUTHORIZED_TRANSACTION);
        dispute.setCustomerStatement("I never made this purchase. I do not recognise this merchant at all.");
        disputeRepository.save(dispute);
    }

    private AppUser user(String username, String password, String name, String email, Role role) {
        AppUser u = new AppUser();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(password));
        u.setFullName(name);
        u.setEmail(email);
        u.setRole(role);
        return userRepository.save(u);
    }

    private Account account(AppUser owner, String number, AccountType type, String balance) {
        Account a = new Account();
        a.setOwner(owner);
        a.setAccountNumber(number);
        a.setType(type);
        a.setBalance(new BigDecimal(balance));
        return accountRepository.save(a);
    }

    private Card card(Account account, String masked, String network) {
        Card c = new Card();
        c.setAccount(account);
        c.setMaskedNumber(masked);
        c.setNetwork(network);
        return cardRepository.save(c);
    }

    private void txn(Account account, Card card, String amount, String merchant,
                     String category, String country, TransactionChannel channel,
                     boolean cardPresent, int daysAgo) {
        Transaction t = new Transaction();
        t.setAccount(account);
        t.setCard(card);
        t.setAmount(new BigDecimal(amount));
        t.setMerchantName(merchant);
        t.setMerchantCategory(category);
        t.setMerchantCountry(country);
        t.setChannel(channel);
        t.setCardPresent(cardPresent);
        t.setStatus(TransactionStatus.POSTED);
        t.setTimestamp(LocalDateTime.now().minusDays(daysAgo).minusHours(3));
        transactionRepository.save(t);
    }
}
