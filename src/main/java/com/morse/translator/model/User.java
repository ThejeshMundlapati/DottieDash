package com.morse.translator.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {
  @Id
  private String id;

  @Indexed(unique = true)
  private String username;

  @Indexed(unique = true)
  private String email;

  private String password;
  private String firstName;
  private String lastName;
  private String bio;

  private int totalXp = 0;
  private int currentStreak = 0;
  private int longestStreak = 0;
  private LocalDate lastActivityDate;

  private List<Integer> completedLessons;
  private int currentLevel = 1;

  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  // Settings
  private boolean soundEnabled = true;
  private boolean darkMode = false;
  private boolean emailNotifications = true;

  // Initialize completedLessons if null
  public List<Integer> getCompletedLessons() {
    if (this.completedLessons == null) {
      this.completedLessons = new ArrayList<>();
    }
    return this.completedLessons;
  }

  public void addXp(int xp) {
    this.totalXp += xp;
    this.updatedAt = LocalDateTime.now();
  }

  public void updateStreak() {
    LocalDate today = LocalDate.now();
    if (lastActivityDate == null) {
      currentStreak = 1;
    } else if (lastActivityDate.equals(today.minusDays(1))) {
      currentStreak++;
    } else if (!lastActivityDate.equals(today)) {
      currentStreak = 1;
    }
    if (currentStreak > longestStreak) {
      longestStreak = currentStreak;
    }
    lastActivityDate = today;
    updatedAt = LocalDateTime.now();
  }

  public void completeLesson(int lessonNumber) {
    if (this.completedLessons == null) {
      this.completedLessons = new ArrayList<>();
    }
    if (!completedLessons.contains(lessonNumber)) {
      completedLessons.add(lessonNumber);
      if (lessonNumber >= currentLevel) {
        currentLevel = lessonNumber + 1;
      }
    }
    updatedAt = LocalDateTime.now();
  }
}