package com.example.policyassistant.controller;

import com.example.policyassistant.repository.PolicyDocumentRepository;
import com.example.policyassistant.repository.QueryLogRepository;
import com.example.policyassistant.service.PolicyRagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyRagService ragService;
    private final PolicyDocumentRepository policyDocumentRepository;
    private final QueryLogRepository queryLogRepository;

    @GetMapping({"/", "/ask"})
    public String ask(@RequestParam(name = "q", required = false) String question, Model model) {
        model.addAttribute("q", question == null ? "" : question);
        model.addAttribute("policies", policyDocumentRepository.findAll());
        model.addAttribute("recent", queryLogRepository.findTop5ByOrderByAskedAtDesc());
        if (question != null && !question.isBlank()) {
            PolicyRagService.AskResult result = ragService.ask(question.trim());
            model.addAttribute("answer", result.answer());
            model.addAttribute("sources", result.sources());
        }
        return "ask";
    }
}
