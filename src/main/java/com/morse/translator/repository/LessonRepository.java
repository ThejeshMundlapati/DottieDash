package com.morse.translator.repository;

import com.morse.translator.model.Lesson;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends MongoRepository<Lesson, String> {
  Optional<Lesson> findByLessonNumber(int lessonNumber);
  List<Lesson> findAllByOrderByLessonNumberAsc();
  List<Lesson> findByDifficulty(String difficulty);
}