# Feature 09 — User Dictionary Service

## 1. Overview
The **User Dictionary Service** manages personalized custom term whitelists per user. Specialized vocabulary (e.g., technical acronyms, proper nouns like *Missari*, *SpringBoot*, *LiveKit*, *NestJS*, *BIAN*) added to a user's dictionary bypass spelling and grammar validation checks across all real-time analysis sessions.

---

## 2. Fast Caching Flow (Redis + PostgreSQL)

```text
 Client Request / Typing Event
               │
               ▼
   User Dictionary Service
               │
               ▼
     Redis Cache Hit? (Key: "user_dict:{userId}")
           /       \
         YES        NO
         /            \
  Return Set        Query PostgreSQL (`user_dictionary`)
                       │
                       ▼
                    Store in Redis (TTL: 24 Hours)
                       │
                       ▼
                    Return Set
```

---

## 3. Database & Caching Architecture

### Relational Schema
```sql
CREATE TABLE user_dictionary (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    word VARCHAR(100) NOT NULL,
    language VARCHAR(10) DEFAULT 'en',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_user_word UNIQUE (user_id, word)
);

CREATE INDEX idx_user_dict_user ON user_dictionary(user_id);
```

---

## 4. Java Implementation with Redis Caching

```java
@Service
public class UserDictionaryService {

    private final UserDictionaryRepository repository;
    private final StringRedisTemplate redisTemplate;
    private static final String CACHE_PREFIX = "user_dict:";

    public UserDictionaryService(UserDictionaryRepository repository, StringRedisTemplate redisTemplate) {
        this.repository = repository;
        this.redisTemplate = redisTemplate;
    }

    public Set<String> getUserWords(UUID userId) {
        String cacheKey = CACHE_PREFIX + userId.toString();
        Set<String> cachedWords = redisTemplate.opsForSet().members(cacheKey);

        if (cachedWords != null && !cachedWords.isEmpty()) {
            return cachedWords;
        }

        // DB Fallback
        List<UserDictionaryEntry> entries = repository.findByUserId(userId);
        Set<String> words = entries.stream()
            .map(e -> e.getWord().toLowerCase())
            .collect(Collectors.toSet());

        if (!words.isEmpty()) {
            redisTemplate.opsForSet().add(cacheKey, words.toArray(new String[0]));
            redisTemplate.expire(cacheKey, Duration.ofHours(24));
        }

        return words;
    }

    @Transactional
    public void addWord(UUID userId, String word) {
        String normalizedWord = word.trim().toLowerCase();
        if (!repository.existsByUserIdAndWord(userId, normalizedWord)) {
            repository.save(new UserDictionaryEntry(userId, normalizedWord, "en"));
            
            // Invalidate/Update Redis cache
            String cacheKey = CACHE_PREFIX + userId.toString();
            redisTemplate.opsForSet().add(cacheKey, normalizedWord);
        }
    }
}
```
