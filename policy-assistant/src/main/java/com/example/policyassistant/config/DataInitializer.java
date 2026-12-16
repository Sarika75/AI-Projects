package com.example.policyassistant.config;

import com.example.policyassistant.model.PolicyDocument;
import com.example.policyassistant.repository.PolicyDocumentRepository;
import com.example.policyassistant.service.PolicyRagService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Map<String, String> POLICY_FILES = Map.of(
            "leave-policy.txt", "Leave Policy",
            "attendance-policy.txt", "Attendance Policy",
            "work-from-home-policy.txt", "Work From Home Policy",
            "benefits-policy.txt", "Employee Benefits Policy"
    );

    private final PolicyDocumentRepository policyDocumentRepository;
    private final PolicyRagService ragService;

    @Override
    public void run(String... args) throws IOException {
        if (policyDocumentRepository.count() == 0) {
            for (Map.Entry<String, String> entry : POLICY_FILES.entrySet()) {
                String content = new ClassPathResource("policies/" + entry.getKey())
                        .getContentAsString(StandardCharsets.UTF_8);
                policyDocumentRepository.save(
                        new PolicyDocument(null, entry.getValue(), entry.getKey(), content));
            }
        }
        for (PolicyDocument document : policyDocumentRepository.findAll()) {
            ragService.index(document);
        }
    }
}
