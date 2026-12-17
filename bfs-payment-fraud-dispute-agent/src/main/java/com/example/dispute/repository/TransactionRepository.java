package com.example.dispute.repository;

import com.example.dispute.model.Account;
import com.example.dispute.model.Transaction;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountOrderByTimestampDesc(Account account);

    List<Transaction> findByAccountAndTimestampAfterOrderByTimestampDesc(Account account, LocalDateTime after);

    @EntityGraph(attributePaths = {"account", "account.owner", "card"})
    Optional<Transaction> findWithDetailsById(Long id);
}
