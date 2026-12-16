# AI-Powered Employee Assistant (AI Services + Tools)

Spring Boot web app where employees chat in natural language with an AI assistant that invokes **Java methods as AI Tools** — it looks up employee records, calculates salaries, and checks leave balances itself. Implements [issue #5](../../issues/5).

## Stack

Spring Boot 3.x · Spring MVC · Spring Data JPA · Spring Security · Thymeleaf · Bootstrap 5 · H2 (in-memory) · LangChain4j `AiServices` + `@Tool` + `ChatMemory` · Ollama · Lombok · Java 21 · Maven

> The issue mentions "Claude through the Anthropic API"; this uses **Ollama** (also listed) since it runs locally with no API key. Also note: the declarative `@AiService` annotation needs `langchain4j-spring-boot-starter`, which is still a beta release — this project wires the assistant with `AiServices.builder()`, the stable programmatic API the annotation delegates to.

## How it works

- `EmployeeAssistant` interface declares the AI service (system instructions + `@UserMessage` + `@MemoryId` per session).
- `AiConfig` builds it with `AiServices.builder()`: chat model (`llama3.2`), the tool class, and a `MessageWindowChatMemory` (last 20 messages) per HTTP session.
- `EmployeeTools` exposes four `@Tool` methods the model can call:
  - `getEmployeeDetails(id)` — full record from H2 (JPA)
  - `calculateAnnualSalary(monthly)` — monthly × 12
  - `checkLeaveBalance(id)` — remaining leave days
  - `remainingLeaveBalance(balance, used)` — leave left after usage
- Every question/answer pair is also logged to the `CHAT_TURN` table and rendered as a chat transcript.

## Prerequisites

- Java 21, Maven
- Ollama running with the chat model (3B for reliable tool calling):

```bash
ollama pull llama3.1:8b
```

## Run

```bash
mvn spring-boot:run
# or
mvn package && java -jar target/employee-assistant-1.0.0.jar
```

Open http://localhost:8083 — log in with `admin`/`admin123` or `user`/`user123`.
(Ports 8080-8082 are in use on this machine; override with `SERVER_PORT`.)

Try: "show me details of employee 3" · "what is the annual salary of employee 5?" · "how many leave days does employee 1 have left?" · "if employee 1 uses 5 more days, what's left?"

H2 console (dev): http://localhost:8083/h2-console — JDBC URL `jdbc:h2:mem:assistant_db`, user `sa`, no password.

## Configuration

| Property | Default | Description |
|---|---|---|
| `ollama.base-url` | `http://localhost:11434` | Ollama server URL (env: `OLLAMA_BASE_URL`) |
| `ollama.chat-model` | `llama3.1:8b` | Model powering the assistant (env: `OLLAMA_CHAT_MODEL`) |
