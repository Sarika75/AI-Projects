package com.example.employeeassistant.controller;

import com.example.employeeassistant.assistant.EmployeeAssistant;
import com.example.employeeassistant.model.ChatTurn;
import com.example.employeeassistant.repository.ChatTurnRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final EmployeeAssistant assistant;
    private final ChatTurnRepository chatTurnRepository;

    @GetMapping({"/", "/chat"})
    public String chat(@RequestParam(name = "q", required = false) String question,
                       Model model, HttpSession session) {
        if (question != null && !question.isBlank()) {
            String answer = assistant.chat(session.getId(), question.trim());
            chatTurnRepository.save(new ChatTurn(null, session.getId(),
                    question.trim(), answer, LocalDateTime.now()));
        }
        model.addAttribute("history",
                chatTurnRepository.findBySessionIdOrderByCreatedAtAsc(session.getId()));
        return "chat";
    }
}
