package com.example.employeesearch.config;

import com.example.employeesearch.model.Employee;
import com.example.employeesearch.repository.EmployeeRepository;
import com.example.employeesearch.service.EmbeddingSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final EmbeddingSearchService searchService;

    @Override
    public void run(String... args) {
        if (employeeRepository.count() == 0) {
            employeeRepository.saveAll(List.of(
                    new Employee(null, "Alice Johnson", "Engineering", "Senior Software Engineer",
                            "Java, Spring Boot, Microservices, Docker, Kubernetes"),
                    new Employee(null, "Bob Smith", "Engineering", "Backend Developer",
                            "Python, Django, REST APIs, PostgreSQL"),
                    new Employee(null, "Carol Davis", "Data Science", "Data Scientist",
                            "Python, Machine Learning, TensorFlow, Pandas, Statistics"),
                    new Employee(null, "David Miller", "Human Resources", "HR Manager",
                            "Recruitment, Employee Relations, Onboarding, Payroll"),
                    new Employee(null, "Emma Wilson", "Marketing", "Digital Marketing Specialist",
                            "SEO, Content Marketing, Google Analytics, Social Media"),
                    new Employee(null, "Frank Brown", "Engineering", "DevOps Engineer",
                            "AWS, Terraform, CI/CD, Jenkins, Linux, Docker"),
                    new Employee(null, "Grace Lee", "Data Science", "ML Engineer",
                            "Python, PyTorch, NLP, Deep Learning, LLMs"),
                    new Employee(null, "Henry Clark", "Finance", "Financial Analyst",
                            "Excel, Financial Modeling, SAP, Budgeting"),
                    new Employee(null, "Ivy Chen", "Engineering", "Frontend Developer",
                            "JavaScript, React, TypeScript, CSS, HTML"),
                    new Employee(null, "Jack Wilson", "Quality Assurance", "QA Engineer",
                            "Selenium, Test Automation, Java, JIRA, API Testing"),
                    new Employee(null, "Karen Taylor", "Sales", "Sales Executive",
                            "CRM, Negotiation, Lead Generation, Salesforce"),
                    new Employee(null, "Leo Martinez", "Engineering", "Java Developer",
                            "Java, Hibernate, MySQL, Spring MVC"),
                    new Employee(null, "Mia Anderson", "Human Resources", "Technical Recruiter",
                            "Talent Sourcing, Interviews, LinkedIn, ATS"),
                    new Employee(null, "Nathan Scott", "Support", "Technical Support Engineer",
                            "Troubleshooting, Customer Service, Networking, SQL")
            ));
        }
        employeeRepository.findAll().forEach(searchService::index);
    }
}
