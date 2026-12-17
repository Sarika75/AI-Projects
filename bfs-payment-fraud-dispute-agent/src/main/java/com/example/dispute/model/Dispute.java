package com.example.dispute.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "disputes")
public class Dispute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "raised_by_id", nullable = false)
    private AppUser raisedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DisputeReason reason;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String customerStatement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DisputeStatus status = DisputeStatus.SUBMITTED;

    // --- Fields populated by the AI triage agent ---
    @Enumerated(EnumType.STRING)
    private FraudCategory fraudCategory;

    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    private RecommendedAction recommendedAction;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String aiRationale;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String aiCustomerMessage;

    private boolean provisionalCreditIssued;

    private String assignedAgent;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String resolutionNote;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    private LocalDateTime resolvedAt;
}
