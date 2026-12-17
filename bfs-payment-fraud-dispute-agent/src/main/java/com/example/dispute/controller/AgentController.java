package com.example.dispute.controller;

import com.example.dispute.model.DisputeStatus;
import com.example.dispute.repository.DisputeRepository;
import com.example.dispute.service.DisputeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/agent")
@RequiredArgsConstructor
public class AgentController {

    private final DisputeRepository disputeRepository;
    private final DisputeService disputeService;

    @GetMapping("/queue")
    public String queue(@RequestParam(required = false) DisputeStatus status, Model model) {
        model.addAttribute("disputes", status != null
                ? disputeRepository.findByStatusOrderByCreatedAtDesc(status)
                : disputeRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("statuses", DisputeStatus.values());
        model.addAttribute("selectedStatus", status);
        return "agent/queue";
    }

    @GetMapping("/disputes/{id}")
    public String review(@PathVariable Long id, Model model) {
        var dispute = disputeService.getDispute(id);
        model.addAttribute("dispute", dispute);
        model.addAttribute("events", disputeService.getTimeline(dispute));
        return "agent/review";
    }

    @PostMapping("/disputes/{id}/triage")
    public String triage(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            var result = disputeService.runTriage(id);
            redirect.addFlashAttribute("success",
                    "AI triage complete: " + result.recommendedAction()
                            + " (risk " + result.riskScore() + "/100)");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/agent/disputes/" + id;
    }

    @PostMapping("/disputes/{id}/decision")
    public String decide(@PathVariable Long id,
                         @RequestParam DisputeStatus decision,
                         @RequestParam(required = false) String note,
                         @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes redirect) {
        try {
            disputeService.applyAgentDecision(id, principal.getUsername(), decision, note);
            redirect.addFlashAttribute("success", "Dispute updated to " + decision);
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/agent/disputes/" + id;
    }

    @PostMapping("/disputes/{id}/note")
    public String note(@PathVariable Long id,
                       @RequestParam String note,
                       @AuthenticationPrincipal UserDetails principal,
                       RedirectAttributes redirect) {
        disputeService.addNote(id, principal.getUsername(), note);
        redirect.addFlashAttribute("success", "Note added.");
        return "redirect:/agent/disputes/" + id;
    }
}
