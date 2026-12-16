package com.example.employeeassistant.config;

import com.example.employeeassistant.model.Employee;
import com.example.employeeassistant.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;

    @Override
    public void run(String... args) {
        if (employeeRepository.count() > 0) {
            return;
        }
        employeeRepository.saveAll(List.of(
                new Employee(null, "Alice Johnson", "Engineering", "Senior Software Engineer", 9500, 18),
                new Employee(null, "Bob Smith", "Engineering", "Backend Developer", 7200, 12),
                new Employee(null, "Carol Davis", "Data Science", "Data Scientist", 8800, 20),
                new Employee(null, "David Miller", "Human Resources", "HR Manager", 8000, 15),
                new Employee(null, "Emma Wilson", "Marketing", "Marketing Specialist", 6500, 8),
                new Employee(null, "Frank Brown", "Engineering", "DevOps Engineer", 8500, 14),
                new Employee(null, "Grace Lee", "Data Science", "ML Engineer", 9200, 22),
                new Employee(null, "Henry Clark", "Finance", "Financial Analyst", 7000, 6)
        ));
    }
}
