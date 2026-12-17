package com.example.dispute.config;

import com.example.dispute.ai.CustomerAssistant;
import com.example.dispute.ai.DisputeTriageAgent;
import com.example.dispute.service.CustomerTools;
import com.example.dispute.service.DisputeTools;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class AiConfig {

    @Bean
    ChatModel triageModel(@Value("${anthropic.base-url}") String baseUrl,
                          @Value("${anthropic.api-key}") String apiKey,
                          @Value("${anthropic.model}") String modelName) {
        return AnthropicChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .timeout(Duration.ofMinutes(3))
                .maxTokens(4096)
                .build();
    }

    @Bean
    ChatModel fastModel(@Value("${anthropic.base-url}") String baseUrl,
                        @Value("${anthropic.api-key}") String apiKey,
                        @Value("${anthropic.fast-model}") String modelName) {
        return AnthropicChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .timeout(Duration.ofMinutes(1))
                .maxTokens(2048)
                .build();
    }

    @Bean
    DisputeTriageAgent disputeTriageAgent(ChatModel triageModel, DisputeTools disputeTools) {
        return AiServices.builder(DisputeTriageAgent.class)
                .chatModel(triageModel)
                .tools(disputeTools)
                .toolArgumentsErrorHandler(ToolArgumentsErrorHandler.sendExceptionMessageToLlm())
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.sendExceptionMessageToLlm())
                .build();
    }

    @Bean
    CustomerAssistant customerAssistant(ChatModel fastModel, CustomerTools customerTools) {
        return AiServices.builder(CustomerAssistant.class)
                .chatModel(fastModel)
                .tools(customerTools)
                .toolArgumentsErrorHandler(ToolArgumentsErrorHandler.sendExceptionMessageToLlm())
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.sendExceptionMessageToLlm())
                .chatMemoryProvider(id -> MessageWindowChatMemory.withMaxMessages(20))
                .build();
    }
}
