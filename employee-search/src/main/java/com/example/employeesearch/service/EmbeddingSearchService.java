package com.example.employeesearch.service;

import com.example.employeesearch.model.Employee;
import com.example.employeesearch.repository.EmployeeRepository;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmbeddingSearchService {

    private final EmbeddingModel embeddingModel;
    private final InMemoryEmbeddingStore<TextSegment> embeddingStore;
    private final EmployeeRepository employeeRepository;

    public void index(Employee employee) {
        String text = describe(employee);
        Metadata metadata = new Metadata();
        metadata.put("employeeId", employee.getId());
        Embedding embedding = embeddingModel.embed(text).content();
        embeddingStore.add(embedding, TextSegment.from(text, metadata));
    }

    public List<EmployeeMatch> search(String query, int maxResults) {
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(
                EmbeddingSearchRequest.builder()
                        .queryEmbedding(queryEmbedding)
                        .maxResults(maxResults)
                        .build());

        List<EmployeeMatch> matches = new ArrayList<>();
        for (EmbeddingMatch<TextSegment> match : result.matches()) {
            Long employeeId = match.embedded().metadata().getLong("employeeId");
            employeeRepository.findById(employeeId)
                    .ifPresent(employee -> matches.add(new EmployeeMatch(employee, match.score())));
        }
        return matches;
    }

    private String describe(Employee employee) {
        return "Employee ID: %d. Name: %s. Department: %s. Designation: %s. Skills: %s."
                .formatted(employee.getId(), employee.getName(), employee.getDepartment(),
                        employee.getDesignation(), employee.getSkills());
    }

    public record EmployeeMatch(Employee employee, double score) {
    }
}
