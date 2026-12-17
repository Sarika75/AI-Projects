package com.example.employeesearch.controller;

import com.example.employeesearch.repository.EmployeeRepository;
import com.example.employeesearch.service.EmbeddingSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class EmployeeController {

    private final EmbeddingSearchService searchService;
    private final EmployeeRepository employeeRepository;

    @GetMapping({"/", "/search"})
    public String search(@RequestParam(name = "q", required = false) String query, Model model) {
        model.addAttribute("q", query == null ? "" : query);
        model.addAttribute("totalEmployees", employeeRepository.count());
        if (query != null && !query.isBlank()) {
            model.addAttribute("results", searchService.search(query.trim(), 5));
        }
        return "search";
    }
}
