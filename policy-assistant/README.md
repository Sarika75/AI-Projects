# Company Policy Question Answering System (RAG)

Spring Boot web app that answers employee questions about company policies using **Retrieval-Augmented Generation** — answers are grounded in the indexed policy documents, not the model's general knowledge. Implements [issue #4](../../issues/4).

## Stack

Spring Boot 3.x · Spring MVC · Spring Data JPA · Spring Security · Thymeleaf · Bootstrap 5 · H2 (in-memory) · LangChain4j + Ollama · Lombok · Java 21 · Maven

> The issue mentions "Claude model through the Anthropic API"; this implementation uses **Ollama** (also listed in the issue) since it runs locally with no API key. To use Claude, swap `OllamaChatModel` for `AnthropicChatModel` (`langchain4j-anthropic`) in `AiConfig`.

## How it works

1. Four sample policy documents (leave, attendance, work-from-home, benefits) ship in `src/main/resources/policies/` and are loaded into H2 via Spring Data JPA.
2. Each document is split into ~300-character chunks (`DocumentSplitters.recursive`).
3. Chunks are embedded with `nomic-embed-text` and stored in an in-memory embedding store.
4. A question is embedded, the top matching chunks become context, and `llama3.2` generates the answer with instructions to use only that context.
5. If no chunk matches above the similarity threshold, the app replies that the information is not available.
6. Every question/answer is logged to the `QUERY_LOG` table (recent questions shown on the page) and matched sources are displayed.

## Prerequisites

- Java 21, Maven
- Ollama running with both models:

```bash
ollama pull llama3.2:1b
ollama pull nomic-embed-text
```

## Run

```bash
mvn spring-boot:run
# or
mvn package && java -jar target/policy-assistant-1.0.0.jar
```

Open http://localhost:8082 — log in with `admin`/`admin123` or `user`/`user123`.
(Port 8081/8080 are taken on this machine; override with `SERVER_PORT`.)

H2 console (dev): http://localhost:8082/h2-console — JDBC URL `jdbc:h2:mem:policy_db`, user `sa`, no password.

## Configuration

| Property | Default | Description |
|---|---|---|
| `ollama.base-url` | `http://localhost:11434` | Ollama server URL (env: `OLLAMA_BASE_URL`) |
| `ollama.chat-model` | `llama3.2:1b` | Model that generates answers (env: `OLLAMA_CHAT_MODEL`) |
| `ollama.embedding-model` | `nomic-embed-text` | Embedding model (env: `OLLAMA_EMBED_MODEL`) |
| `rag.max-results` | `4` | Chunks retrieved per question (env: `RAG_MAX_RESULTS`) |
| `rag.min-score` | `0.55` | Minimum similarity to count as relevant (env: `RAG_MIN_SCORE`) |
