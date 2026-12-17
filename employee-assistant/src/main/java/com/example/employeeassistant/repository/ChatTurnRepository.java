package com.example.employeeassistant.repository;

import com.example.employeeassistant.model.ChatTurn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatTurnRepository extends JpaRepository<ChatTurn, Long> {

    List<ChatTurn> findBySessionIdOrderByCreatedAtAsc(String sessionId);
}
