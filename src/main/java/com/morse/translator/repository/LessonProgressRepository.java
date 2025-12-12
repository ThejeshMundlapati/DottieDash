package com.morse.translator.repository;

import com.morse.translator.model.LessonProgress;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LessonProgressRepository extends MongoRepository<LessonProgress, String> {
  List<LessonProgress> findByUserId(String userId);
  Optional<LessonProgress> findByUserIdAndLessonNumber(String userId, int lessonNumber);
  List<LessonProgress> findByUserIdAndCompleted(String userId, boolean completed);
  void deleteByUserId(String userId);
}