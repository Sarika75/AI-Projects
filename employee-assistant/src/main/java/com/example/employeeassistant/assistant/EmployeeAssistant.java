package com.example.employeeassistant.assistant;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface EmployeeAssistant {

    @SystemMessage("""
            You are an employee assistant for the company HR department.
            Always use the provided tools when a request needs employee data
            or a calculation — never invent employee details, salaries or
            leave balances. If the employee ID is unknown, ask the user for it.
            Call one tool at a time with literal argument values, and wait for
            its result before deciding the next step. Answer concisely.
            """)
    String chat(@MemoryId String sessionId, @UserMessage String message);
}
