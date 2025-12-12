package com.morse.translator.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "lessons")
public class Lesson {
  @Id
  private String id;

  private int lessonNumber;
  private String title;
  private String description;
  private List<String> characters;
  private int xpReward;
  private String difficulty; // BEGINNER, INTERMEDIATE, ADVANCED

  public Lesson(int lessonNumber, String title, String description,
                List<String> characters, int xpReward, String difficulty) {
    this.lessonNumber = lessonNumber;
    this.title = title;
    this.description = description;
    this.characters = characters;
    this.xpReward = xpReward;
    this.difficulty = difficulty;
  }
}