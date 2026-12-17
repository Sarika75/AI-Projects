package com.example.dispute.controller;

import com.example.dispute.ai.CustomerAssistant;
import com.example.dispute.model.AppUser;
import com.example.dispute.model.Dispute;
import com.example.dispute.model.DisputeReason;
import com.example.dispute.model.DisputeStatus;
import com.example.dispute.model.Transaction;
import com.example.dispute.repository.AccountRepository;
import com.example.dispute.repository.AppUserRepository;
import com.example.dispute.repository.CardRepository;
import com.example.dispute.repository.DisputeRepository;
import com.example.dispute.repository.TransactionRepository;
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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final AppUserRepository userRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final DisputeRepository disputeRepository;
    private final DisputeService disputeService;
    private final CustomerAssistant customerAssistant;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails principal, Model model) {
        AppUser user = currentUser(principal);
        var accounts = accountRepository.findByOwner(user);
        var recent = accounts.stream()
                .flatMap(a -> transactionRepository.findByAccountOrderByTimestampDesc(a).stream())
                .limit(8).toList();
        var disputes = disputeRepository.findByRaisedByOrderByCreatedAtDesc(user);
        model.addAttribute("user", user);
        model.addAttribute("accounts", accounts);
        model.addAttribute("cards", accounts.stream()
                .flatMap(a -> cardRepository.findByAccount(a).stream()).toList());
        model.addAttribute("recentTransactions", recent);
        model.addAttribute("disputes", disputes);
        model.addAttribute("openDisputes", openDisputeMap(disputes));
        return "customer/dashboard";
    }

    @GetMapping("/transactions")
    public String transactions(@AuthenticationPrincipal UserDetails principal, Model model) {
        AppUser user = currentUser(principal);
        List<Transaction> txns = accountRepository.findByOwner(user).stream()
                .flatMap(a -> transactionRepository.findByAccountOrderByTimestampDesc(a).stream())
                .toList();
        model.addAttribute("transactions", txns);
        model.addAttribute("openDisputes",
                openDisputeMap(disputeRepository.findByRaisedByOrderByCreatedAtDesc(user)));
        return "customer/transactions";
    }

    @GetMapping("/disputes/new")
    public String newDispute(@RequestParam Long transactionId,
                             @AuthenticationPrincipal UserDetails principal, Model model) {
        AppUser user = currentUser(principal);
        Transaction txn = transactionRepository.findWithDetailsById(transactionId).orElseThrow();
        if (!txn.getAccount().getOwner().getId().equals(user.getId())) {
            throw new SecurityException("Not your transaction");
        }
        model.addAttribute("transaction", txn);
        model.addAttribute("reasons", DisputeReason.values());
        return "customer/dispute-new";
    }

    @PostMapping("/disputes")
    public String createDispute(@RequestParam Long transactionId,
                                @RequestParam DisputeReason reason,
                                @RequestParam String statement,
                                @AuthenticationPrincipal UserDetails principal,
                                RedirectAttributes redirect) {
        try {
            var dispute = disputeService.raiseDispute(
                    currentUser(principal), transactionId, reason, statement);
            redirect.addFlashAttribute("success", "Dispute #" + dispute.getId() + " submitted.");
            return "redirect:/customer/disputes/" + dispute.getId();
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/customer/transactions";
        }
    }

    @GetMapping("/disputes")
    public String disputes(@AuthenticationPrincipal UserDetails principal, Model model) {
        model.addAttribute("disputes",
                disputeRepository.findByRaisedByOrderByCreatedAtDesc(currentUser(principal)));
        return "customer/disputes";
    }

    @GetMapping("/disputes/{id}")
    public String disputeDetail(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails principal, Model model) {
        var dispute = disputeService.getDispute(id);
        AppUser user = currentUser(principal);
        if (!dispute.getRaisedBy().getId().equals(user.getId())) {
            throw new SecurityException("Not your dispute");
        }
        model.addAttribute("dispute", dispute);
        model.addAttribute("events", disputeService.getTimeline(dispute));
        return "customer/dispute-detail";
    }

    @GetMapping("/assistant")
    public String assistant() {
        return "customer/assistant";
    }

    @PostMapping("/assistant")
    @ResponseBody
    public String chat(@AuthenticationPrincipal UserDetails principal,
                       @RequestParam String message) {
        AppUser user = currentUser(principal);
        try {
            return customerAssistant.chat(user.getId(),
                    "[username: " + user.getUsername() + "] " + message);
        } catch (Exception e) {
            return "Sorry, the assistant is unavailable right now. (" + e.getMessage() + ")";
        }
    }

    private AppUser currentUser(UserDetails principal) {
        return userRepository.findByUsername(principal.getUsername()).orElseThrow();
    }

    /** Maps transaction id -> open dispute id, so the UI can link instead of offering Report. */
    private java.util.Map<Long, Long> openDisputeMap(List<Dispute> disputes) {
        java.util.Map<Long, Long> map = new java.util.HashMap<>();
        disputes.stream()
                .filter(d -> !List.of(DisputeStatus.APPROVED, DisputeStatus.REJECTED, DisputeStatus.RESOLVED)
                        .contains(d.getStatus()))
                .forEach(d -> map.put(d.getTransaction().getId(), d.getId()));
        return map;
    }
}
