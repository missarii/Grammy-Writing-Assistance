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

