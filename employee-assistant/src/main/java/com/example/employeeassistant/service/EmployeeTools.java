package com.example.employeeassistant.service;

import com.example.employeeassistant.repository.EmployeeRepository;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmployeeTools {

    private final EmployeeRepository employeeRepository;

    @Tool("Get details of an employee by their employee ID")
    public String getEmployeeDetails(@P("employee ID number") Long employeeId) {
        return employeeRepository.findById(employeeId)
                .map(e -> "Employee ID: %d, Name: %s, Department: %s, Designation: %s, Monthly salary: $%.0f, Leave balance: %d days"
                        .formatted(e.getId(), e.getName(), e.getDepartment(),
                                e.getDesignation(), e.getMonthlySalary(), e.getLeaveBalance()))
                .orElse("No employee found with ID " + employeeId);
    }

    @Tool("Calculate the annual salary from a monthly salary")
    public String calculateAnnualSalary(@P("monthly salary amount") double monthlySalary) {
        return "Annual salary: $" + String.format("%.0f", monthlySalary * 12);
    }

    @Tool("Check the remaining leave balance of an employee by their employee ID")
    public String checkLeaveBalance(@P("employee ID number") Long employeeId) {
        return employeeRepository.findById(employeeId)
                .map(e -> "%s (ID %d) has %d days of leave remaining"
                        .formatted(e.getName(), e.getId(), e.getLeaveBalance()))
                .orElse("No employee found with ID " + employeeId);
    }

    @Tool("Calculate the leave balance remaining after using a number of leave days")
    public String remainingLeaveBalance(@P("current leave balance in days") int currentBalance,
                                        @P("number of leave days used") int daysUsed) {
        return "Remaining leave balance: " + Math.max(0, currentBalance - daysUsed) + " days";
    }
}
