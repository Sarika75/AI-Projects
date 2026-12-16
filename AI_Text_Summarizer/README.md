# AI Text Summarizer

Console-based AI text summarizer built with Spring Boot and LangChain4j, backed by a local Ollama LLM. Implements [issue #2](../../issues/2).

## Features

- Accepts lengthy, multi-line text pasted into the console
- Summaries in **bullet points** at a chosen length: `short`, `medium`, or `detailed`
- Extracts **keywords** and **key takeaways** from the text

## Prerequisites

- Java 17+
- Maven 3.6+
- [Ollama](https://ollama.com) installed and running

```bash
ollama pull llama3.2:1b
```

## Run

```bash
mvn spring-boot:run
```

or build a jar:

```bash
mvn package
java -jar target/AI_Text_Summarizer-1.0.0.jar
```

## Usage

1. Choose a summary length (`short` / `medium` / `detailed`), or press Enter for `medium`.
2. Paste your text, then type `END` on a new line.
3. The bullet-point summary, keywords, and key takeaways are printed.
4. Repeat for another text, or type `exit` to quit.

## Configuration

| Property | Default | Description |
|---|---|---|
| `ollama.base-url` | `http://localhost:11434` | Ollama server URL (env: `OLLAMA_BASE_URL`) |
| `ollama.model-name` | `llama3.2:1b` | Ollama model to use (env: `OLLAMA_MODEL`) |
