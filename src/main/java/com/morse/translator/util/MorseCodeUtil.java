package com.morse.translator.util;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class MorseCodeUtil {

  private static final Map<Character, String> TEXT_TO_MORSE = new HashMap<>();
  private static final Map<String, Character> MORSE_TO_TEXT = new HashMap<>();

  static {
    // Letters
    TEXT_TO_MORSE.put('A', ".-");
    TEXT_TO_MORSE.put('B', "-...");
    TEXT_TO_MORSE.put('C', "-.-.");
    TEXT_TO_MORSE.put('D', "-..");
    TEXT_TO_MORSE.put('E', ".");
    TEXT_TO_MORSE.put('F', "..-.");
    TEXT_TO_MORSE.put('G', "--.");
    TEXT_TO_MORSE.put('H', "....");
    TEXT_TO_MORSE.put('I', "..");
    TEXT_TO_MORSE.put('J', ".---");
    TEXT_TO_MORSE.put('K', "-.-");
    TEXT_TO_MORSE.put('L', ".-..");
    TEXT_TO_MORSE.put('M', "--");
    TEXT_TO_MORSE.put('N', "-.");
    TEXT_TO_MORSE.put('O', "---");
    TEXT_TO_MORSE.put('P', ".--.");
    TEXT_TO_MORSE.put('Q', "--.-");
    TEXT_TO_MORSE.put('R', ".-.");
    TEXT_TO_MORSE.put('S', "...");
    TEXT_TO_MORSE.put('T', "-");
    TEXT_TO_MORSE.put('U', "..-");
    TEXT_TO_MORSE.put('V', "...-");
    TEXT_TO_MORSE.put('W', ".--");
    TEXT_TO_MORSE.put('X', "-..-");
    TEXT_TO_MORSE.put('Y', "-.--");
    TEXT_TO_MORSE.put('Z', "--..");

    // Numbers
    TEXT_TO_MORSE.put('0', "-----");
    TEXT_TO_MORSE.put('1', ".----");
    TEXT_TO_MORSE.put('2', "..---");
    TEXT_TO_MORSE.put('3', "...--");
    TEXT_TO_MORSE.put('4', "....-");
    TEXT_TO_MORSE.put('5', ".....");
    TEXT_TO_MORSE.put('6', "-....");
    TEXT_TO_MORSE.put('7', "--...");
    TEXT_TO_MORSE.put('8', "---..");
    TEXT_TO_MORSE.put('9', "----.");

    // Special characters
    TEXT_TO_MORSE.put('.', ".-.-.-");
    TEXT_TO_MORSE.put(',', "--..--");
    TEXT_TO_MORSE.put('?', "..--..");
    TEXT_TO_MORSE.put('\'', ".----.");
    TEXT_TO_MORSE.put('!', "-.-.--");
    TEXT_TO_MORSE.put('/', "-..-.");
    TEXT_TO_MORSE.put('(', "-.--.");
    TEXT_TO_MORSE.put(')', "-.--.-");
    TEXT_TO_MORSE.put('&', ".-...");
    TEXT_TO_MORSE.put(':', "---...");
    TEXT_TO_MORSE.put(';', "-.-.-.");
    TEXT_TO_MORSE.put('=', "-...-");
    TEXT_TO_MORSE.put('+', ".-.-.");
    TEXT_TO_MORSE.put('-', "-....-");
    TEXT_TO_MORSE.put('_', "..--.-");
    TEXT_TO_MORSE.put('"', ".-..-.");
    TEXT_TO_MORSE.put('$', "...-..-");
    TEXT_TO_MORSE.put('@', ".--.-.");
    TEXT_TO_MORSE.put(' ', "/");

    // Build reverse map
    for (Map.Entry<Character, String> entry : TEXT_TO_MORSE.entrySet()) {
      MORSE_TO_TEXT.put(entry.getValue(), entry.getKey());
    }
  }

  public String textToMorse(String text) {
    if (text == null || text.isEmpty()) {
      return "";
    }

    StringBuilder morse = new StringBuilder();
    text = text.toUpperCase();

    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      if (TEXT_TO_MORSE.containsKey(c)) {
        morse.append(TEXT_TO_MORSE.get(c));
        if (i < text.length() - 1 && c != ' ') {
          morse.append(" ");
        }
      }
    }

    return morse.toString().trim();
  }

  public String morseToText(String morse) throws IllegalArgumentException {
    if (morse == null || morse.isEmpty()) {
      return "";
    }

    StringBuilder text = new StringBuilder();
    String[] words = morse.split(" / | /|/ ");

    for (int w = 0; w < words.length; w++) {
      String word = words[w];
      if (word.equals("/") || word.isEmpty()) {
        text.append(" ");
        continue;
      }

      String[] letters = word.split(" ");
      for (String letter : letters) {
        if (letter.isEmpty()) continue;

        if (MORSE_TO_TEXT.containsKey(letter)) {
          text.append(MORSE_TO_TEXT.get(letter));
        } else {
          throw new IllegalArgumentException(
              "Invalid Morse code sequence: '" + letter + "'. " +
                  "Please use dots (.) and dashes (-) separated by spaces, " +
                  "and use ' / ' or '/' to separate words."
          );
        }
      }

      if (w < words.length - 1) {
        text.append(" ");
      }
    }

    return text.toString().trim();
  }

  public boolean isValidMorse(String morse) {
    if (morse == null || morse.isEmpty()) {
      return true;
    }

    String[] words = morse.split(" / | /|/ ");
    for (String word : words) {
      if (word.equals("/") || word.isEmpty()) continue;

      String[] letters = word.split(" ");
      for (String letter : letters) {
        if (letter.isEmpty()) continue;
        if (!MORSE_TO_TEXT.containsKey(letter)) {
          return false;
        }
      }
    }
    return true;
  }

  public String getMorseForCharacter(char c) {
    return TEXT_TO_MORSE.get(Character.toUpperCase(c));
  }

  public Character getCharacterForMorse(String morse) {
    return MORSE_TO_TEXT.get(morse);
  }

  public Map<Character, String> getAllMorseCodes() {
    return new HashMap<>(TEXT_TO_MORSE);
  }
}