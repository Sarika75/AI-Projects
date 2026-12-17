package com.example.dispute.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface CustomerAssistant {

    @SystemMessage("""
            You are a helpful banking support assistant for a retail bank's fraud dispute
            portal. Answer the customer's questions about their disputes, transactions and
            what happens next. Use the tools to look up real data - never invent dispute
            statuses or transaction details. The customer's username is provided at the
            start of each message. Be concise, professional and empathetic. If asked to
            perform an action you cannot do (like raising a dispute), explain how to do it
            in the portal instead.
            """)
    String chat(@MemoryId Long memoryId, @UserMessage String message);
}
