# Feature 08 — Document History & Versioning Engine

## 1. Overview
The **Document History & Versioning Engine** tracks every incremental update, edit, and AI-driven revision performed on user documents. Built on Hibernate/JPA, it supports version snapshot creation, visual diff comparison, and one-click version rollback capabilities.

---

## 2. Relational Entity Structure

```text
       ┌────────────────────────┐
       │       Document         │
       ├────────────────────────┤
       │ id: UUID               │
       │ title: String          │
       │ currentVersion: int    │
       │ createdAt: Instant     │
       └───────────┬────────────┘
                   │ 1
                   │
                   │ *
       ┌───────────┴────────────┐
       │    DocumentVersion     │
       ├────────────────────────┤
       │ id: UUID               │
       │ documentId: UUID       │
       │ versionNumber: int     │
       │ content: String        │
       │ changeSummary: String  │
       │ createdAt: Instant     │
       └────────────────────────┘
```

---

## 3. JPA Domain Entities (`Document.java` & `DocumentVersion.java`)

```java
@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String title;

    @Column(name = "current_version")
    private int currentVersion = 1;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentVersion> versions = new ArrayList<>();

    // Helper method to add snapshot
    public void createVersionSnapshot(String content, String changeSummary) {
        this.currentVersion++;
        DocumentVersion version = new DocumentVersion(this, this.currentVersion, content, changeSummary);
        this.versions.add(version);
    }
}
```

---

## 4. Version Rollback Service Implementation

```java
@Service
@Transactional
public class DocumentVersionService {

    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository versionRepository;

    public DocumentVersionService(DocumentRepository documentRepository, DocumentVersionRepository versionRepository) {
        this.documentRepository = documentRepository;
        this.versionRepository = versionRepository;
    }

    public DocumentVersion restoreVersion(UUID documentId, int targetVersionNumber) {
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new EntityNotFoundException("Document not found: " + documentId));

        DocumentVersion targetVersion = versionRepository.findByDocumentIdAndVersionNumber(documentId, targetVersionNumber)
            .orElseThrow(() -> new EntityNotFoundException("Version not found: " + targetVersionNumber));

        // Create new top-level version representing the rollback operation
        document.createVersionSnapshot(
            targetVersion.getContent(),
            "Restored from Version " + targetVersionNumber
        );

        documentRepository.save(document);
        return document.getVersions().get(document.getVersions().size() - 1);
    }
}
```
