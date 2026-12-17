package com.example.dispute.repository;

import com.example.dispute.model.Account;
import com.example.dispute.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByOwner(AppUser owner);
}
