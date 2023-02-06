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

