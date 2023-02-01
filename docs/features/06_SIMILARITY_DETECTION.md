# Feature 06 — Similarity & Plagiarism Detection Engine

## 1. Overview
The **Internal Similarity & Plagiarism Detection Engine** performs semantic vector matching across a user's local document repository. It computes dense vector embeddings for input text and queries a PostgreSQL database enhanced with the `pgvector` extension using Cosine Similarity metrics.

---

## 2. Embedding Architecture & Vector Workflow

```text
  Input Document Text
          │
          ▼
  Sentence Splitter
          │
          ▼
  Local Embedding Model  ──► (Generates 384-d or 768-d Vector Float Array)
          │
          ▼
  PostgreSQL Query  ─────► SELECT doc_id, 1 - (embedding <=> :queryVector) AS similarity
                           FROM document_embeddings
                           WHERE user_id = :userId
                           ORDER BY similarity DESC LIMIT 5;
          │
          ▼
  Similarity Match Report (e.g. 91% match with "Document 2")
```

---

## 3. Database Schema (`pgvector`)

```sql
-- Enable vector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Embedding storage table
CREATE TABLE document_embeddings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    sentence_index INT NOT NULL,
    sentence_text TEXT NOT NULL,
    embedding vector(384),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Cosine similarity HNSW index for ultra-fast vector retrieval
CREATE INDEX ON document_embeddings USING hnsw (embedding vector_cosine_ops);
```

---

## 4. Java Embedding & Repository Implementation

### JPA Vector Repository Method (`DocumentEmbeddingRepository.java`)
```java
public interface DocumentEmbeddingRepository extends JpaRepository<DocumentEmbedding, UUID> {

    @Query(value = """
        SELECT e.document_id AS matchDocId, 
               e.sentence_text AS matchedText,
               (1 - (e.embedding <=> CAST(:vector AS vector))) AS similarityScore
        FROM document_embeddings e
        WHERE e.document_id != :currentDocId
        ORDER BY similarityScore DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<SimilarityMatchProjection> findTopSimilarSentences(
        @Param("currentDocId") UUID currentDocId,
        @Param("vector") String vectorString,
        @Param("limit") int limit
    );
}
```

### Similarity Detector Service
```java
@Service
public class SimilarityService {

    private final EmbeddingModel embeddingModel;
    private final DocumentEmbeddingRepository repository;

    public SimilarityService(EmbeddingModel embeddingModel, DocumentEmbeddingRepository repository) {
        this.embeddingModel = embeddingModel;
        this.repository = repository;
    }

    public SimilarityReport checkSimilarity(UUID currentDocId, String text) {
        float[] vector = embeddingModel.embed(text);
        String vectorStr = Arrays.toString(vector);

        List<SimilarityMatchProjection> matches = repository.findTopSimilarSentences(currentDocId, vectorStr, 5);
        double maxScore = matches.isEmpty() ? 0.0 : matches.get(0).getSimilarityScore() * 100;

        return new SimilarityReport(currentDocId, Math.round(maxScore * 10.0) / 10.0, matches);
    }
}
```
