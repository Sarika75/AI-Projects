# BFS Payment Fraud Dispute Agent

Capstone project: an AI-assisted payment fraud dispute portal for a retail bank.
Customers report suspicious card transactions; a Claude-powered triage agent
gathers evidence via tools, classifies the fraud, scores the risk, recommends an
action and can take bounded autonomous actions (block card, issue provisional
credit). Human fraud analysts review the AI output and apply the final decision.

## Tech stack

- Java 21, Spring Boot 3.x (Spring MVC)
- Spring Data JPA + H2 (file-based; optional MySQL 8 profile included)
- Spring Security (form login, role-based access: `CUSTOMER` / `AGENT`)
- Thymeleaf + Bootstrap 5
- Claude via the Anthropic API (LangChain4j `AnthropicChatModel`) through the
  Tekstac LLM gateway
- Lombok, Maven

## AI agents

| Agent | Model | Purpose |
|---|---|---|
| `DisputeTriageAgent` | `global.anthropic.claude-sonnet-5-5` | Evidence-gathering triage with tools; returns a structured `TriageResult` (fraud category, risk score, recommended action, rationale, customer message) |
| `CustomerAssistant` | `global.anthropic.claude-haiku-5-5` | Customer-facing chat assistant answering questions about disputes using tools |

Triage tools available to the agent: `getDisputeDetails`, `getRecentTransactions`,
`getCustomerDisputeHistory`, `blockCard`, `issueProvisionalCredit`, `addAuditNote`.

## Configuration

| Env var | Default | Purpose |
|---|---|---|
| `ANTHROPIC_API_KEY` | `changeme` | LiteLLM virtual key (`sk-...`) for the Tekstac gateway (**required**) |
| `ANTHROPIC_BASE_URL` | `https://llmgw-wp.tekstac.com/v1` | Anthropic-compatible endpoint; LangChain4j appends `/messages` |
| `ANTHROPIC_MODEL` | `global.anthropic.claude-sonnet-5-5` | Triage model |
| `ANTHROPIC_FAST_MODEL` | `global.anthropic.claude-haiku-5-5` | Chat assistant model |
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | file H2 under `./data` | Datasource |
| `SERVER_PORT` | `8080` | HTTP port |
| `SEED_DEMO_DATA` | `true` | Seed demo users/accounts/transactions on first start |

## Run

```bash
export ANTHROPIC_API_KEY=<your-tekstac-gateway-key>
mvn spring-boot:run
```

App: http://localhost:8080 — uses file-based H2 (`./data/fraud_dispute_db`),
console at `/h2-console`. No external database required.

### Optional: MySQL 8

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## Demo users

| Username | Password | Role |
|---|---|---|
| `alice` | `alice123` | CUSTOMER |
| `bob` | `bob123` | CUSTOMER |
| `agent` | `agent123` | AGENT (fraud analyst) |

Seeded data includes normal spend history for Alice plus a suspicious burst of
foreign card-not-present transactions, one of which is pre-filed as a dispute so
the agent queue is populated on first login.

## Flow

1. Customer logs in → sees accounts, cards and transactions → clicks
   **Report fraud** → picks a reason and describes the issue.
2. Analyst opens the dispute in the **agent queue** → clicks **Run triage**.
3. The Claude agent calls tools to inspect the dispute, recent activity and
   dispute history, optionally blocks the card or issues provisional credit,
   then returns a structured triage decision that is persisted and audited.
4. Analyst reviews the AI recommendation and applies a decision
   (`UNDER_REVIEW`, `ESCALATED`, `APPROVED`, `REJECTED`, `RESOLVED`).
   Approving a dispute reverses the transaction and credits the account.
5. Every step is recorded on the dispute timeline (`DisputeEvent` audit log).
