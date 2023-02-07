# Grammy Writing Assistance

> **Self-Hosted, Privacy-First Real-Time AI & Deterministic Writing Assistant**
> Built with **Java 21**, **Spring Boot 3.x**, **Hibernate/JPA**, **Spring WebSocket**, **PostgreSQL + pgvector**, **Redis**, **RabbitMQ**, and **Local AI Integration (<1GB Models / Xenora Runtime)**.

---

## 🌟 Overview

**Grammy Writing Assistance** is an enterprise-grade full-stack Java application designed to analyze, correct, rewrite, and enhance user writing in real time. Unlike cloud-dependent solutions (such as Grammarly or QuillBot), Grammy runs entirely self-hosted, ensuring complete data privacy and security by leveraging local AI model runtimes alongside deterministic Java-native NLP engines.

Grammy features a hybrid analysis architecture: fast, deterministic Java rules handle grammar, spelling, dictionary matching, and vector similarity in milliseconds, while a local small LLM handles creative and contextual tasks like sentence rewriting, paraphrasing, tone transformation, and deep writing feedback.

---

## 🚀 Key Features

* ⚡ **Real-Time Asynchronous Analysis**: Low-latency typing analysis via Spring WebSockets with client-side debouncing (~300–500ms).
* ✍️ **Deterministic Grammar & Spelling Engine**: Fast, rule-based NLP powered by LanguageTool/OpenNLP and custom Java algorithms.
* 🤖 **Local AI Core**: Deep sentence rewriting, tone conversion, formalization, and paraphrasing using local GGUF/small LLM models (<1GB RAM footprint).
* 🔍 **Internal Vector Similarity & Plagiarism Engine**: Sentence embedding generation paired with PostgreSQL `pgvector` for fast document-to-document similarity matching.
* 📊 **Writing Quality Scoring**: Heuristic and AI-driven quality index covering Clarity, Readability, Vocabulary, Structure, and Consistency.
* 📚 **Document History & Version Control**: Full document revision management with change tracking built on Hibernate/JPA.
* 📖 **Personalized User Dictionary**: Custom word whitelist to suppress false-positive spelling flags across workspace sessions.
* 🎨 **Java-Centric UI**: Server-rendered Thymeleaf interface powered by HTML5, Vanilla CSS, and modern asynchronous JavaScript — requiring zero heavy node/frontend frameworks.

---

## 📂 Documentation Index

Detailed architectural and implementation documentation is organized in the [`docs/`](./docs) directory:

| Document | Feature | Description |
| :--- | :--- | :--- |
| 🛠️ [**Tech Stack Specification**](./docs/TECH_STACK.md) | **Tech Stack** | Full breakdown of backend, database, caching, messaging, AI runtime, and DevOps dependencies. |
| 🏗️ [**System Architecture**](./docs/ARCHITECTURE.md) | **System Architecture** | High-level system design, hybrid engine routing, microservices migration plan, and database ERD. |
| ✍️ [**01. Grammar & Spelling Correction**](./docs/features/01_GRAMMAR_AND_SPELLING.md) | **Grammar & Spelling Correction** | Rule-based Java NLP engine powered by LanguageTool for tense, punctuation, subject-verb agreement, and spelling errors. |
| 📝 [**02. Sentence Rewriting**](./docs/features/02_SENTENCE_REWRITING.md) | **Sentence Rewriting** | Context-aware sentence transformation across 5 styles (Clear, Concise, Professional, Technical, Academic, Friendly). |
| 🎭 [**03. Tone Detection**](./docs/features/03_TONE_DETECTION.md) | **Tone Detection** | Multi-label tone analysis identifying Professional, Formal, Informal, Urgent, Confident, and Persuasive registers. |
| 👔 [**04. Formal/Informal Conversion**](./docs/features/04_FORMAL_INFORMAL_CONVERSION.md) | **Formal/Informal Conversion** | Bidirectional register adjustment (Informal ↔ Formal, Casual ↔ Professional) using local LLM prompts. |
| 🔄 [**05. Paraphrasing**](./docs/features/05_PARAPHRASING.md) | **Paraphrasing** | Meaning-preserving restructuring with fine-grained creativity (temperature) and length expansion/contraction controls. |
| 🔍 [**06. Similarity & Plagiarism Detection**](./docs/features/06_SIMILARITY_DETECTION.md) | **Plagiarism/Similarity Detection** | Internal document embedding generation paired with PostgreSQL `pgvector` Cosine Similarity and n-gram Jaccard matching. |
| 📊 [**07. Writing Quality Scoring**](./docs/features/07_WRITING_QUALITY_SCORE.md) | **Writing-Quality Scoring** | Combined score index (0-100) evaluating Readability (Flesch-Kincaid), Vocabulary Diversity (TTR), Clarity, and Structure. |
| 📚 [**08. Document History & Versioning**](./docs/features/08_DOCUMENT_VERSIONING.md) | **Document History/Versioning** | Full document revision snapshot management, change tracking, and rollback capabilities built on Hibernate/JPA. |
| 📖 [**09. User Dictionary Service**](./docs/features/09_USER_DICTIONARY.md) | **User Dictionaries** | Personalized custom word list manager with Redis caching to suppress false-positive spelling alerts. |
| ⚡ [**10. Real-Time Suggestion Pipeline**](./docs/features/10_REALTIME_SUGGESTION_PIPELINE.md) | **Real-Time Suggestions** | Asynchronous live analysis streaming over Spring WebSockets with client-side 400ms debouncing. |

---

## 🏛️ High-Level System Architecture

```text
                                 ┌───────────────────────────┐
                                 │     Browser (Thymeleaf)   │
                                 └─────────────┬─────────────┘
                                               │
                                           HTTPS / WSS
                                               │
                                               ▼
                                 ┌───────────────────────────┐
                                 │      Spring Gateway       │
                                 └─────────────┬─────────────┘
                                               │
               ┌───────────────────────────────┼───────────────────────────────┐
               │                               │                               │
               ▼                               ▼                               ▼
    ┌────────────────────┐          ┌────────────────────┐          ┌────────────────────┐
    │    Auth Service    │          │  Document Service  │          │  Analysis Service  │
    └────────────────────┘          └────────────────────┘          └──────────┬─────────┘
                                                                               │
                                            ┌──────────────────────────────────┴──────────────────────────────────┐
                                            │                                                                     │
                                            ▼                                                                     ▼
                                ┌───────────────────────┐                                             ┌───────────────────────┐
                                │ Deterministic Engines │                                             │      AI Service       │
                                ├───────────────────────┤                                             ├───────────────────────┤
                                │  - Spelling / Grammar │                                             │  - Rewrite / Tone     │
                                │  - User Dictionary    │                                             │  - Paraphrase         │
                                │  - Similarity Search  │                                             │  - Quality Feedback   │
                                └───────────┬───────────┘                                             └───────────┬───────────┘
                                            │                                                                     │
                                            ▼                                                                     ▼
                                ┌───────────────────────┐                                             ┌───────────────────────┐
                                │  PostgreSQL + pgvector│                                             │  Local AI Gateway     │
                                └───────────────────────┘                                             │  (Xenora / Local LLM) │
                                                                                                      └───────────────────────┘
```

---

## 🛠️ Technology Stack Overview

* **JDK**: Modern Java 21 LTS (Virtual Threads, Records, Pattern Matching, Sealed Classes)
* **Backend**: Spring Boot 3.x, Spring MVC, Spring WebSocket (STOMP), Spring Security, Spring Data JPA
* **ORM & Database**: Hibernate 6.x, PostgreSQL 16 with `pgvector`
* **Caching & Messaging**: Redis (Analysis caching & Dictionary lookup), RabbitMQ (Async event distribution)
* **AI Runtime**: Spring AI / REST interface connecting to a sub-1GB local model server (Xenora / llama.cpp HTTP server / Ollama)
* **NLP**: LanguageTool Java API / Apache OpenNLP
* **Frontend**: Thymeleaf, HTML5, CSS3 (Vanilla design tokens, dark mode), Modern ES6 JavaScript (STOMP/SockJS client)

---

### 🤖 Local Neural AI Setup (Self-Hosted Model)

Grammy automatically connects to a local neural LLM (e.g. `qwen2.5:0.5b` — 397MB footprint) running on `http://localhost:11434`:

1. **Pull and Start the Local LLM**:
   ```bash
   ollama pull qwen2.5:0.5b
   ```
2. **Run Spring Boot**:
   ```bash
   mvn spring-boot:run
   ```
3. Open `http://localhost:8080` in your browser. All toolbar actions (**✨ Professional Rewrite**, **✂️ Concise**, **👔 Make Formal**, **💬 Make Casual**) now route directly to the local neural model.

---

## ⚖️ Privacy & Security Philosophy

Grammy is built from the ground up to respect user privacy:
1. **Zero External API Calls**: Text data never leaves your infrastructure or local workstation.
2. **Local Model Operations**: LLM inference runs locally inside isolated runtime processes.
3. **Encrypted Storage**: Sensitive document payloads and user metadata use AES-256 at rest and TLS 1.3 in transit.

---

## 📄 License

This project is open-source under the [MIT License](LICENSE).
