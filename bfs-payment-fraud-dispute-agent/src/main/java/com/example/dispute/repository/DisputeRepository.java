package com.example.dispute.repository;

import com.example.dispute.model.AppUser;
import com.example.dispute.model.Dispute;
import com.example.dispute.model.DisputeStatus;
import com.example.dispute.model.Transaction;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DisputeRepository extends JpaRepository<Dispute, Long> {

    @EntityGraph(attributePaths = {"transaction", "transaction.account", "raisedBy"})
    List<Dispute> findByRaisedByOrderByCreatedAtDesc(AppUser raisedBy);

    @EntityGraph(attributePaths = {"transaction", "transaction.account", "raisedBy"})
    List<Dispute> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"transaction", "transaction.account", "raisedBy"})
    List<Dispute> findByStatusOrderByCreatedAtDesc(DisputeStatus status);

    @EntityGraph(attributePaths = {"transaction", "transaction.account", "transaction.card", "raisedBy"})
    Optional<Dispute> findWithDetailsById(Long id);

    boolean existsByTransactionAndStatusNotIn(Transaction transaction, List<DisputeStatus> statuses);

    Optional<Dispute> findFirstByTransactionAndStatusNotIn(Transaction transaction, List<DisputeStatus> statuses);

    List<Dispute> findByRaisedBy(AppUser raisedBy);
}
