package com.example.dispute.repository;

import com.example.dispute.model.Account;
import com.example.dispute.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountOrderByTimestampDesc(Account account);

    List<Transaction> findByAccountAndTimestampAfterOrderByTimestampDesc(Account account, LocalDateTime after);
}
