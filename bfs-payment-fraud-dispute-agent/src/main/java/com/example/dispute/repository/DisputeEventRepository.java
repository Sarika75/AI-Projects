package com.example.dispute.repository;

import com.example.dispute.model.Dispute;
import com.example.dispute.model.DisputeEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DisputeEventRepository extends JpaRepository<DisputeEvent, Long> {

    List<DisputeEvent> findByDisputeOrderByTimestampAsc(Dispute dispute);
}
