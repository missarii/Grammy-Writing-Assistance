# Grammy Writing Assistance — System Architecture

This document outlines the master architectural design of **Grammy Writing Assistance**, detailing system topology, hybrid engine mechanics, microservices decomposition roadmap, event-driven pipelines, and persistence patterns.

---

## 1. High-Level Architecture Topology

Grammy utilizes a **Hybrid Processing Architecture** that splits analysis requests between deterministic Java NLP engines and a local AI runtime server:

```text
                               ┌─────────────────────────────┐
                               │  Browser (Thymeleaf UI)     │
                               │  STOMP / WebSocket Client   │
                               └──────────────┬──────────────┘
                                              │ WSS / HTTP
                                              ▼
                               ┌─────────────────────────────┐
                               │   Spring Cloud API Gateway  │
                               │   (Security, Auth, Router)  │
                               └──────────────┬──────────────┘
                                              │
               ┌──────────────────────────────┼──────────────────────────────┐
               │                              │                              │
               ▼                              ▼                              ▼
    ┌────────────────────┐         ┌────────────────────┐         ┌────────────────────┐
    │    Auth Service    │         │  Document Service  │         │  Analysis Service  │
    │  (Spring Security) │         │ (Spring Data JPA)  │         │ (Orchestrator)     │
    └────────────────────┘         └────────────────────┘         └──────────┬─────────┘
                                                                             │
                                           ┌─────────────────────────────────┴─────────────────────────────────┐
                                           │                                                                   │
                                           ▼                                                                   ▼
                               ┌───────────────────────┐                                           ┌───────────────────────┐
                               │ Deterministic Engines │                                           │   Local AI Gateway    │
                               ├───────────────────────┤                                           ├───────────────────────┤
                               │  - Spelling Engine    │                                           │  - Spring AI Client   │
                               │  - Grammar Rules      │                                           │  - Local Model HTTP   │
                               │  - Custom Dictionary  │                                           │    (Xenora / GGUF)    │
                               │  - Vector Similarity  │                                           └───────────┬───────────┘
                               └───────────┬───────────┘                                                       │
                                           │                                                                   │
                                           ▼                                                                   ▼
                               ┌───────────────────────┐                                           ┌───────────────────────┐
                               │ PostgreSQL + pgvector │                                           │ Local AI Model Server │
                               │        Redis          │                                           │ (<1GB RAM Model)      │
                               └───────────────────────┘                                           └───────────────────────┘
```

---

## 2. Hybrid AI & Deterministic Engine Architecture

Grammy solves latency and compute limitations by partitioning features according to computational complexity and determinism:

```text
                               ┌─────────────────────────────┐
                               │  Incoming Document Payload  │
                               └──────────────┬──────────────┘
                                              │
                                              ▼
                               ┌─────────────────────────────┐
                               │ Writing Analysis Orchestrator│
                               └──────────────┬──────────────┘
                                              │
                      ┌───────────────────────┴───────────────────────┐
                      │                                               │
                      ▼                                               ▼
         ┌─────────────────────────┐                     ┌─────────────────────────┐
         │  Deterministic Engines  │                     │       AI Service        │
         ├─────────────────────────┤                     ├─────────────────────────┤
         │  • Spelling Correction  │                     │  • Sentence Rewriting   │
         │  • Grammar Rule Check   │                     │  • Paraphrase Engine    │
         │  • User Dictionary Filter│                     │  • Tone Conversion      │
         │  • Vector Similarity    │                     │  • Advanced Feedback    │
         └────────────┬────────────┘                     └────────────┬────────────┘
                      │                                               │
           Latency: <15ms                                  Latency: 200-800ms
                      │                                               │
                      └───────────────────────┬───────────────────────┘
                                              │
                                              ▼
                               ┌─────────────────────────────┐
                               │ Combined Analysis Response  │
                               └─────────────────────────────┘
```

### Deterministic Sub-Systems (Java-Native)
1. **Spelling Engine**: Dictionary lookup + Levenshtein distance candidate scoring.
2. **Grammar Engine**: Rule-based POS (Part-of-Speech) tag evaluation via LanguageTool API.
3. **User Dictionary**: Direct SHA-256 / Redis set membership check.
4. **Vector Similarity**: Sentence embedding generation + PostgreSQL `pgvector` HNSW index search.

### Local AI Sub-Systems (LLM Runtime)
1. **Sentence Rewriting**: Dynamic prompt execution across 6 styles (Clear, Professional, etc.).
2. **Paraphrasing Engine**: Controlled context transformation with length/creativity parameters.
3. **Tone Analysis**: Zero-shot multi-label tone classification.
4. **Formal / Informal Conversion**: Style transfer without semantic degradation.

---

## 3. Microservices Migration & Service Catalog

Grammy is structured as a **Modular Monolith** first, designed with clean domain boundaries to enable zero-friction split into microservices:

| Service Name | Primary Responsibility | Port | Persistence |
| :--- | :--- | :--- | :--- |
| `grammy-gateway` | Spring Cloud Gateway, SSL termination, Rate limiting | `8080` | None |
| `grammy-auth` | User identity, JWT issuance, Password hashing | `8081` | PostgreSQL (`users`) |
| `grammy-user` | User preferences, custom dictionaries | `8082` | PostgreSQL & Redis |
| `grammy-document` | Document state, version history snapshots | `8083` | PostgreSQL (`documents`, `versions`) |
| `grammy-analysis` | Real-time orchestrator, STOMP WebSocket broker | `8084` | Redis (Cache) |
| `grammy-grammar` | LanguageTool deterministic rule worker | `8085` | Memory / Local Dictionary |
| `grammy-ai` | Local model HTTP gateway, Spring AI provider | `8086` | Redis (AI Request Cache) |
| `grammy-similarity` | Embedding calculation & pgvector store worker | `8087` | PostgreSQL (`pgvector`) |

---

## 4. Event-Driven Pipeline (RabbitMQ Integration)

When asynchronous processing is required (e.g., auto-saving document history versions, heavy plagiarism checks), Grammy uses an event-driven AMQP pattern:

```text
  [ User Types ] ──► ( WebSocket ) ──► [ Document Controller ]
                                               │
                                               ▼
                                   { DocumentChangedEvent }
                                               │
                                               ▼
                                 ┌───────────────────────────┐
                                 │     RabbitMQ Exchange     │
                                 │    "grammy.doc.exchange" │
                                 └─────────────┬─────────────┘
                                               │
                 ┌─────────────────────────────┼─────────────────────────────┐
                 │ Routing: "doc.analyze"      │ Routing: "doc.version"      │ Routing: "doc.similarity"
                 ▼                             ▼                             ▼
   ┌───────────────────────────┐ ┌───────────────────────────┐ ┌───────────────────────────┐
   │  Analysis Queue           │ │  Versioning Queue         │ │  Similarity Queue         │
   └─────────────┬─────────────┘ └─────────────┬─────────────┘ └─────────────┬─────────────┘
                 │                             │                             │
                 ▼                             ▼                             ▼
   ┌───────────────────────────┐ ┌───────────────────────────┐ ┌───────────────────────────┐
   │ Analysis Worker           │ │ Versioning Worker         │ │ Similarity Worker         │
   └───────────────────────────┘ └───────────────────────────┘ └───────────────────────────┘
```

---

## 5. Design Patterns Applied

1. **Strategy Pattern**: `AiProvider` interface with `LocalAiProvider` and `CloudAiProvider` implementations for seamless runtime switching.
2. **Chain of Responsibility**: Sequential text processing pipeline (Sanitization → Dictionary Filter → Grammar Rules → AI Enhancement).
3. **Observer Pattern**: WebSocket session lifecycle tracking and event distribution.
4. **Builder Pattern**: Constructing complex analysis responses (`AnalysisResponse.builder()`).
5. **DTO & Specification Pattern**: Decoupling persistence entities from client views and enabling flexible database query filters.
