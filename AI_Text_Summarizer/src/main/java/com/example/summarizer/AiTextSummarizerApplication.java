package com.example.summarizer;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.Duration;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

@SpringBootApplication
public class AiTextSummarizerApplication implements CommandLineRunner {

    private static final Set<String> LEVELS = Set.of("short", "medium", "detailed");

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.model-name:llama3.2:1b}")
    private String modelName;

    public static void main(String[] args) {
        SpringApplication.run(AiTextSummarizerApplication.class, args);
    }

    @Override
    public void run(String... args) {
        ChatModel chatModel = OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(modelName)
                .timeout(Duration.ofMinutes(5))
                .build();

        System.out.println("=== AI Text Summarizer ===");
        System.out.println("Model: " + modelName + " @ " + ollamaBaseUrl);

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nSummary length (short/medium/detailed) or 'exit' [medium]: ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String level = scanner.nextLine().trim().toLowerCase();
                if ("exit".equals(level)) {
                    System.out.println("Goodbye!");
                    break;
                }
                if (level.isEmpty()) {
                    level = "medium";
                }
                if (!LEVELS.contains(level)) {
                    System.out.println("Please choose short, medium or detailed.");
                    continue;
                }

                System.out.println("Paste your text. Type END on a new line when finished:");
                StringBuilder text = new StringBuilder();
                boolean finished = false;
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if ("END".equalsIgnoreCase(line.trim())) {
                        finished = true;
                        break;
                    }
                    text.append(line).append('\n');
                }
                if (!finished) {
                    break;
                }
                String input = text.toString().trim();
                if (input.isEmpty()) {
                    System.out.println("No text entered.");
                    continue;
                }

                System.out.println("\nGenerating summary...");
                String summary = ask(chatModel, summaryPrompt(level, input));
                System.out.println("Extracting keywords and key takeaways...");
                String extras = ask(chatModel, extrasPrompt(input));

                System.out.println("\n===== Summary =====");
                System.out.println(summary);
                System.out.println("\n===== Keywords & Key Takeaways =====");
                System.out.println(extras);
            }
        }
    }

    private String ask(ChatModel chatModel, String prompt) {
        ChatResponse response = chatModel.chat(List.of(
                SystemMessage.from("You are an expert text summarizer."),
                UserMessage.from(prompt)));
        return response.aiMessage().text().trim();
    }

    private String summaryPrompt(String level, String text) {
        String detail = switch (level) {
            case "short" -> "a brief summary of 2-3 bullet points";
            case "detailed" -> "a detailed summary of 7-10 bullet points covering all important aspects";
            default -> "a summary of 4-6 bullet points";
        };
        return """
                Summarize the text below as %s.
                Output only the bullet points, nothing else.

                Text:
                ---
                %s
                ---
                """.formatted(detail, text);
    }

    private String extrasPrompt(String text) {
        return """
                For the text below, output exactly these two sections:

                Keywords:
                <up to 10 important keywords, comma-separated>

                Key Takeaways:
                - <3-5 bullet points with the most important takeaways>

                Text:
                ---
                %s
                ---
                """.formatted(text);
    }
}
