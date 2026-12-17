package com.example.dispute.ai;

import com.example.dispute.model.FraudCategory;
import com.example.dispute.model.RecommendedAction;
import dev.langchain4j.model.output.structured.Description;

@Description("Structured triage decision for a payment fraud dispute")
public record TriageResult(
        @Description("Most likely fraud category for the disputed transaction")
        FraudCategory fraudCategory,

        @Description("Risk score from 0 (certainly legitimate dispute/friendly error) to 100 (certain fraud or certain first-party abuse)")
        int riskScore,

        @Description("Recommended next step for the bank")
        RecommendedAction recommendedAction,

        @Description("Concise internal rationale for a human fraud analyst, referencing the evidence gathered via tools")
        String rationale,

        @Description("Short, empathetic message that can be sent to the customer explaining the status of their dispute")
        String customerMessage) {
}
