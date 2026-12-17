# AI Chat Application

Console-based AI chat application built with Spring Boot and LangChain4j, backed by a local Ollama LLM. Implements [issue #1](../../issues/1).

## Prerequisites

- Java 17+
- Maven 3.6+
- [Ollama](https://ollama.com) installed and running

```bash
# install Ollama (Linux)
curl -fsSL https://ollama.com/install.sh | sh

# pull the model used by default
ollama pull llama3.2:1b
```

## Run

```bash
mvn spring-boot:run
```

or build a jar:

```bash
mvn package
java -jar target/ai-chat-application-1.0.0.jar
```

Type a question, press Enter, and the LLM response is printed. The conversation keeps context across questions. Type `exit` to quit.

## Configuration

| Property | Default | Description |
|---|---|---|
| `ollama.base-url` | `http://localhost:11434` | Ollama server URL (env: `OLLAMA_BASE_URL`) |
| `ollama.model-name` | `llama3.2:1b` | Ollama model to chat with (env: `OLLAMA_MODEL`) |
