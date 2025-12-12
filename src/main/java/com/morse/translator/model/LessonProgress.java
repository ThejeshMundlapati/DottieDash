package com.morse.translator.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "lesson_progress")
public class LessonProgress {
  @Id
  private String id;

  private String userId;
  private int lessonNumber;
  private int score;
  private int totalQuestions;
  private int correctAnswers;
  private boolean completed;
  private int xpEarned;
  private LocalDateTime completedAt;
  private LocalDateTime startedAt;

  public LessonProgress(String userId, int lessonNumber) {
    this.userId = userId;
    this.lessonNumber = lessonNumber;
    this.startedAt = LocalDateTime.now();
    this.score = 0;
    this.totalQuestions = 0;
    this.correctAnswers = 0;
    this.completed = false;
    this.xpEarned = 0;
  }
}