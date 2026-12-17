package com.example.policyassistant.repository;

import com.example.policyassistant.model.PolicyDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyDocumentRepository extends JpaRepository<PolicyDocument, Long> {
}
