package com.grammy.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_dictionary", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "word"})
})
public class UserDictionaryEntry {

    @Id
    private UUID id = UUID.randomUUID();

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String word;

    private Instant createdAt = Instant.now();

    public UserDictionaryEntry() {}

    public UserDictionaryEntry(UUID userId, String word) {
        this.userId = userId;
        this.word = word.trim().toLowerCase();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getWord() { return word; }
    public Instant getCreatedAt() { return createdAt; }
}
