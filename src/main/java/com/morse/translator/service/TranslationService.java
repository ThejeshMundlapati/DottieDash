package com.morse.translator.service;

import com.morse.translator.model.TranslationHistory;
import com.morse.translator.repository.TranslationHistoryRepository;
import com.morse.translator.util.MorseCodeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TranslationService {

  private final MorseCodeUtil morseCodeUtil;
  private final TranslationHistoryRepository historyRepository;

  public String translateTextToMorse(String text, String userId) {
    String morse = morseCodeUtil.textToMorse(text);

    if (userId != null) {
      TranslationHistory history = new TranslationHistory(
          userId, text, morse, "TEXT_TO_MORSE"
      );
      historyRepository.save(history);
    }

    return morse;
  }

  public String translateMorseToText(String morse, String userId)
      throws IllegalArgumentException {
    String text = morseCodeUtil.morseToText(morse);

    if (userId != null) {
      TranslationHistory history = new TranslationHistory(
          userId, morse, text, "MORSE_TO_TEXT"
      );
      historyRepository.save(history);
    }

    return text;
  }

  public boolean validateMorse(String morse) {
    return morseCodeUtil.isValidMorse(morse);
  }

  public List<TranslationHistory> getUserHistory(String userId) {
    return historyRepository.findByUserIdOrderByCreatedAtDesc(userId);
  }

  public List<TranslationHistory> getRecentHistory(String userId) {
    return historyRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId);
  }

  public void clearUserHistory(String userId) {
    historyRepository.deleteByUserId(userId);
  }
}