package com.example.policyassistant.service;

import com.example.policyassistant.model.PolicyDocument;
import com.example.policyassistant.model.QueryLog;
import com.example.policyassistant.repository.QueryLogRepository;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PolicyRagService {

    public static final String NOT_AVAILABLE =
            "I don't have information about that in the company policy documents.";

    private final ChatModel chatModel;
    private final EmbeddingModel embeddingModel;
    private final InMemoryEmbeddingStore<TextSegment> embeddingStore;
    private final QueryLogRepository queryLogRepository;

    @Value("${rag.max-results:4}")
    private int maxResults;

    @Value("${rag.min-score:0.55}")
    private double minScore;

    public void index(PolicyDocument policyDocument) {
        Metadata metadata = new Metadata();
        metadata.put("source", policyDocument.getTitle());
        metadata.put("documentId", policyDocument.getId());

        Document document = Document.from(policyDocument.getContent(), metadata);
        List<TextSegment> segments = DocumentSplitters.recursive(300, 30).split(document);

        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
        embeddingStore.addAll(embeddings, segments);
    }

    public AskResult ask(String question) {
        Embedding queryEmbedding = embeddingModel.embed(question).content();
        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(
                EmbeddingSearchRequest.builder()
                        .queryEmbedding(queryEmbedding)
                        .maxResults(maxResults)
                        .build());

        List<EmbeddingMatch<TextSegment>> matches = result.matches().stream()
                .filter(match -> match.score() >= minScore)
                .toList();

        String answer;
        if (matches.isEmpty()) {
            answer = NOT_AVAILABLE;
        } else {
            String context = matches.stream()
                    .map(match -> match.embedded().text())
                    .collect(Collectors.joining("\n\n"));
            answer = chatModel.chat(List.of(
                    SystemMessage.from("You are a company policy assistant. Answer briefly using only the provided context."),
                    UserMessage.from(buildPrompt(context, question))
            )).aiMessage().text().trim();
        }

        QueryLog log = new QueryLog();
        log.setQuestion(question);
        log.setAnswer(answer);
        log.setAskedAt(LocalDateTime.now());
        queryLogRepository.save(log);

        List<SourceMatch> sources = matches.stream()
                .map(match -> new SourceMatch(
                        match.embedded().metadata().getString("source"), match.score()))
                .toList();
        return new AskResult(answer, sources);
    }

    private String buildPrompt(String context, String question) {
        return """
                Context from company policy documents:
                %s

                Question: %s

                Answer the question in 2-3 short sentences using only the context above. If the answer is not in the context, say that the information is not available in the policy documents.""".formatted(context, question);
    }

    public record AskResult(String answer, List<SourceMatch> sources) {
    }

    public record SourceMatch(String documentTitle, double score) {
    }
}
