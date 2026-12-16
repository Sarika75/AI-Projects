package com.example.policyassistant.repository;

import com.example.policyassistant.model.QueryLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QueryLogRepository extends JpaRepository<QueryLog, Long> {

    List<QueryLog> findTop5ByOrderByAskedAtDesc();
}
