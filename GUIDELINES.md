# Grammy Writing Assistance

> **Client-Driven Internship Project — AI-Ready Writing & Language Assistance Platform**

## 1. Why This Project Exists

This project is designed to simulate a **real software engineering client engagement** for internship students.

The students are given a client requirement for a product similar to **Grammarly**, focused on:

* Language assistance
* Grammar and spelling
* Writing improvement
* Paraphrasing
* Personal dictionaries
* Real-time suggestions
* Document management

The students should **not simply start coding from this document**.

They are expected to communicate with the client, understand the business requirement, ask questions, identify missing requirements, propose solutions, and then design and develop the product.

The purpose is to teach students how software is actually developed in a professional environment:

```text
Client Requirement
        ↓
Client Discussion
        ↓
Requirement Analysis
        ↓
Solution Proposal
        ↓
System Design
        ↓
Development
        ↓
Testing
        ↓
Client Demo
        ↓
Client Feedback
        ↓
Improvement
        ↓
Final Product
```

---

# 2. Client Requirement

The client wants a writing assistance platform that can help users improve their written communication.

The initial requested capabilities are:

1. **Grammar & Spelling Correction**
2. **Sentence Rewriting**
3. **Tone Detection**
4. **Formal / Informal Conversion**
5. **Paraphrasing**
6. **Similarity / Plagiarism Detection**
7. **Writing Quality Scoring**
8. **Document History & Versioning**
9. **User Dictionaries**
10. **Real-Time Writing Suggestions**

The exact requirements should be discussed and clarified with the client before implementation.

---

# 3. Expected Student Responsibilities

Students should act as a real software development team.

They must:

* Talk with the client.
* Understand the business problem.
* Gather functional requirements.
* Gather non-functional requirements.
* Ask clarification questions.
* Identify technical constraints.
* Prepare use cases.
* Design the architecture.
* Design the database.
* Design APIs.
* Select appropriate technologies.
* Estimate development effort.
* Implement the system.
* Test the system.
* Demonstrate the product to the client.
* Collect feedback.
* Make required changes.
* Prepare technical documentation.

---

# 4. Suggested Technology

The core implementation should demonstrate modern Java technologies:

```text
Java 21
Spring Boot 3.x
Spring MVC
Spring Security
Hibernate / JPA
PostgreSQL
Redis
RabbitMQ
Spring WebSocket
Thymeleaf
HTML / CSS / JavaScript
Docker
```

Optional NLP:

```text
LanguageTool
Apache OpenNLP
Custom NLP algorithms
```

---

# 5. AI Is Optional

AI should **not be treated as the entire product**.

Students should first determine from the client requirements where conventional software, NLP, or AI is appropriate.

Possible AI integrations include:

```text
NLP
Text Generation
Local LLM
Generative AI
Embeddings
Semantic Search
Computer Vision
OCR
Speech-to-Text
Text-to-Speech
Document Intelligence
AI Agents
RAG
```

For example:

| Requirement           | Possible Approach         |
| --------------------- | ------------------------- |
| Spelling              | Java + Dictionary/NLP     |
| Grammar               | LanguageTool/NLP          |
| User Dictionary       | Java + PostgreSQL + Redis |
| Versioning            | Java + Hibernate          |
| Real-time suggestions | Spring WebSocket          |
| Similarity            | Algorithms + pgvector     |
| Rewrite               | NLP / Generative AI       |
| Paraphrasing          | Generative AI             |
| Tone                  | NLP / AI                  |
| OCR                   | Computer Vision           |
| Voice writing         | Speech AI                 |

The students must justify **why** they selected a particular technology.

---

# 6. AI Architecture

AI should be implemented as a replaceable component.

```text
                    Grammy Application
                           |
                      AI Interface
                           |
             ┌─────────────┼─────────────┐
             ↓             ↓             ↓
         Local AI       Cloud AI       No AI
```

Possible local runtimes:

```text
Ollama
llama.cpp
Xenora Runtime
```

The application should not become permanently dependent on one AI provider.

---

# 7. Core Architecture

A recommended starting architecture:

```text
Browser
   ↓
Spring Boot
   ↓
Application Modules
   ├── Authentication
   ├── Documents
   ├── Grammar
   ├── Spelling
   ├── Rewriting
   ├── Tone
   ├── Paraphrasing
   ├── Similarity
   ├── Quality Scoring
   ├── Dictionary
   └── Real-Time Suggestions
          ↓
 PostgreSQL / Redis / RabbitMQ
          ↓
       Optional AI
```

Students may propose a different architecture after analyzing the client's requirements.

---

# 8. Main Functional Areas

### Grammar & Spelling

Detect errors and provide corrections.

### Writing

Improve clarity, structure, readability, and sentence quality.

### Dictionary

Allow users to add custom words that should not be flagged.

### Paraphrasing

Rewrite text while attempting to preserve the original meaning.

### Tone

Identify and optionally transform communication tone.

### Similarity

Compare documents or text using exact, lexical, and semantic techniques.

### Versioning

Store document revisions and allow users to view or restore previous versions.

### Real-Time Assistance

Provide suggestions while the user is writing using WebSockets.

---

# 9. Client-Driven AI Expansion

The client may later request additional functionality.

For example:

```text
Client:
"We also want users to upload a scanned document."

Students:
"An OCR/computer-vision module could extract the text."

Client:
"We also want users to generate a summary."

Students:
"A text-generation/LLM module could provide summarization."
```

Therefore, the system should be designed as an **AI-ready platform** rather than a single-purpose grammar checker.

---

# 10. Expected Documents

Students should produce:

```text
Requirements Specification
Solution Design Document
System Architecture
Database Design
API Documentation
Test Plan
Deployment Guide
User Documentation
```

---

# 11. Final Objective

The objective is **not simply to build a Grammarly clone**.

The objective is to teach students how to take a client's business requirement and turn it into a real software product.

Students should demonstrate:

```text
Client Communication
        +
Requirement Engineering
        +
Java Development
        +
Spring Boot
        +
Hibernate/JPA
        +
Database Design
        +
Real-Time Systems
        +
NLP
        +
Optional AI
        +
Testing
        +
DevOps
        +
System Design
```

> **The client provides the problem.
> The students discover the requirements, propose the solution, choose the technology, build the product, and validate it with the client.**

That is the main reason for creating **Grammy Writing Assistance** as an internship project.

