package com.morse.translator.repository;

import com.morse.translator.model.TranslationHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TranslationHistoryRepository extends MongoRepository<TranslationHistory, String> {
  List<TranslationHistory> findByUserIdOrderByCreatedAtDesc(String userId);
  List<TranslationHistory> findTop10ByUserIdOrderByCreatedAtDesc(String userId);
  void deleteByUserId(String userId);
}