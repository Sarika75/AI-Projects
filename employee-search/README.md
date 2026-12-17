# Employee Information Search Using Embeddings

Spring Boot web app that searches employee records using **natural-language queries** — matching by *meaning* (embedding similarity) instead of exact keywords. Implements [issue #3](../../issues/3).

## Stack

Spring Boot 3.x · Spring MVC · Spring Data JPA · Spring Security · Thymeleaf · Bootstrap 5 · H2 (in-memory) · LangChain4j + Ollama · Lombok · Java 21 · Maven

> Note: the issue lists MySQL 8; this project uses embedded **H2** (no server setup required). Swap the datasource in `application.properties` to switch to MySQL.

## How it works

1. On startup, a sample dataset of 14 employees (ID, name, department, designation, skills) is seeded into H2.
2. Each employee's profile text is converted to a vector by Ollama's `nomic-embed-text` model and stored in an in-memory embedding store.
3. Your search query is embedded the same way; the store returns the most similar employee records by cosine similarity.

## Prerequisites

- Java 21, Maven
- Ollama running with the embedding model:

```bash
ollama pull nomic-embed-text
```

## Run

```bash
mvn spring-boot:run
# or
mvn package && java -jar target/employee-search-1.0.0.jar
```

Open http://localhost:8081 — log in with `admin`/`admin123` or `user`/`user123`.
(Port 8081 is the default here because this machine's Tomcat already uses 8080; override with `SERVER_PORT=8080`.)

Try queries like "machine learning expert", "java backend developer", "who handles recruitment".

H2 console (dev): http://localhost:8081/h2-console — JDBC URL `jdbc:h2:mem:employee_db`, user `sa`, no password.

## Configuration

| Property | Default | Description |
|---|---|---|
| `ollama.base-url` | `http://localhost:11434` | Ollama server URL (env: `OLLAMA_BASE_URL`) |
| `ollama.embedding-model` | `nomic-embed-text` | Ollama embedding model (env: `OLLAMA_EMBED_MODEL`) |
