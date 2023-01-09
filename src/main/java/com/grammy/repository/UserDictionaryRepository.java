package com.grammy.repository;

import com.grammy.model.UserDictionaryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserDictionaryRepository extends JpaRepository<UserDictionaryEntry, UUID> {
    List<UserDictionaryEntry> findByUserId(UUID userId);
    boolean existsByUserIdAndWord(UUID userId, String word);
}
