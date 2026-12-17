package com.example.dispute.service;

import com.example.dispute.model.Dispute;
import com.example.dispute.repository.AppUserRepository;
import com.example.dispute.repository.DisputeRepository;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CustomerTools {

    private final DisputeRepository disputeRepository;
    private final AppUserRepository userRepository;

    @Tool("Lists the given customer's disputes with current status and AI assessment, newest first.")
    @Transactional(readOnly = true)
    public String getMyDisputes(String username) {
        return userRepository.findByUsername(username)
                .map(user -> {
                    List<Dispute> disputes = disputeRepository.findByRaisedByOrderByCreatedAtDesc(user);
                    if (disputes.isEmpty()) {
                        return "The customer has no disputes.";
                    }
                    StringBuilder sb = new StringBuilder();
                    disputes.forEach(d -> sb.append(
                            "- Dispute #%d over %s %s at %s | status=%s | filed %s%s\n".formatted(
                                    d.getId(), d.getTransaction().getAmount(),
                                    d.getTransaction().getCurrency(),
                                    d.getTransaction().getMerchantName(),
                                    d.getStatus(), d.getCreatedAt().toLocalDate(),
                                    d.getAiCustomerMessage() != null
                                            ? " | update: " + d.getAiCustomerMessage() : "")));
                    return sb.toString();
                })
                .orElse("Unknown customer: " + username);
    }
}
