# Grammy Writing Assistance — Technology Stack Specification

This document provides a comprehensive technical breakdown of all libraries, frameworks, tools, engines, and infrastructure components used in **Grammy Writing Assistance**.

---

## 1. Core Technical Matrix

| Layer | Component / Technology | Specification & Version | Rationale & Usage |
| :--- | :--- | :--- | :--- |
| **Language** | Modern Java | **Java 21 LTS** | Virtual threads (Loom), Records, Pattern Matching, Sealed Types, CompletableFuture. |
| **Application Framework** | Spring Boot | **3.2.x+** | Enterprise foundation, IOC, Auto-configuration, Actuator metrics. |
| **Web & API** | Spring MVC & Spring Web | **Spring Framework 6.x** | REST controllers, JSON serialization (Jackson), DTO validation. |
| **Real-Time Communication** | Spring WebSocket | **STOMP over SockJS / WSS** | Asynchronous bi-directional typing stream analysis (~300-500ms debounce). |
| **Security & Auth** | Spring Security | **Spring Security 6.x** | Stateless JWT authentication, RBAC (`ROLE_USER`, `ROLE_ADMIN`), BCrypt hashing. |
| **ORM / Data Access** | Hibernate / Spring Data JPA | **Hibernate 6.4+** | Domain entities, custom repositories, version change tracking, lazy loading. |
| **Database Engine** | PostgreSQL | **PostgreSQL 16** | Relational document version persistence, ACID transactional safety. |
| **Vector Search** | `pgvector` | **pgvector 0.5+** | High-performance document embedding storage & Cosine/L2 similarity queries. |
| **Database Migrations** | Flyway | **Flyway 10.x** | Versioned SQL database migrations (`V1__init.sql`, `V2__pgvector.sql`). |
| **Caching Layer** | Redis | **Redis 7.x (Lettuce client)** | Analysis request hash caching (SHA-256 keys), User Dictionary lookup cache. |
| **Event Broker** | RabbitMQ | **RabbitMQ 3.12+ (AMQP)** | Asynchronous decoupled event routing (`document.changed`, `analysis.completed`). |
| **AI Integration** | Spring AI & OpenAI Client | **Spring AI 0.8+** | Abstracted client layer interfacing with Local Model Runtime via standard OpenAI HTTP schema. |
| **Local AI Model Server** | Local Model Gateway | **Xenora Runtime / llama.cpp / Ollama** | Self-hosted sub-1GB GGUF model execution (e.g., Qwen2.5-0.5B, TinyLlama 1.1B, Phi-3 mini GGUF quantized). |
| **Deterministic Rule NLP** | LanguageTool & OpenNLP | **LanguageTool 6.3+ / OpenNLP 2.3+** | Ultra-fast (<15ms) rule-based spelling, grammar, punctuation, subject-verb agreement checks. |
| **Frontend Framework** | Thymeleaf + WebJars | **Thymeleaf 3.1+** | Modern server-side HTML rendering; zero Node.js compile toolchain needed. |
| **Frontend Styling & Logic** | Vanilla CSS3 + Modern ES6 JS | **HTML5 / ES6 JavaScript** | Custom CSS design tokens, Glassmorphism UI, Dark Mode, native WebSocket client. |
| **Build & Dependencies** | Apache Maven | **Maven 3.9+** | Declarative project object model (`pom.xml`), dependency management. |
| **Testing Stack** | JUnit 5, Mockito, Testcontainers | **JUnit 5.10 / Testcontainers 1.19** | Integration testing against real PostgreSQL/pgvector and Redis instances. |
| **Observability** | Micrometer, Prometheus, Grafana | **Micrometer / Actuator** | Latency breakdown (Deterministic vs AI latency), WebSocket connection metrics. |
| **Containerization** | Docker & Docker Compose | **Docker Engine 24+** | Multi-stage image build and orchestration manifest (`docker-compose.yml`). |

---

