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
@Document(collection = "translation_history")
public class TranslationHistory {
  @Id
  private String id;

  private String userId;
  private String inputText;
  private String outputText;
  private String translationType; // TEXT_TO_MORSE or MORSE_TO_TEXT
  private LocalDateTime createdAt = LocalDateTime.now();

  public TranslationHistory(String userId, String inputText,
                            String outputText, String translationType) {
    this.userId = userId;
    this.inputText = inputText;
    this.outputText = outputText;
    this.translationType = translationType;
    this.createdAt = LocalDateTime.now();
  }
}