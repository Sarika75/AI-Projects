package com.example.dispute.repository;

import com.example.dispute.model.Account;
import com.example.dispute.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findByAccount(Account account);
}
