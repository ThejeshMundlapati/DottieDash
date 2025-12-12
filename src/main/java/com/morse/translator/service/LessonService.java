package com.morse.translator.service;

import com.morse.translator.model.Lesson;
import com.morse.translator.model.LessonProgress;
import com.morse.translator.model.User;
import com.morse.translator.repository.LessonRepository;
import com.morse.translator.repository.LessonProgressRepository;
import com.morse.translator.repository.UserRepository;
import com.morse.translator.util.MorseCodeUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class LessonService {

  private final LessonRepository lessonRepository;
  private final LessonProgressRepository progressRepository;
  private final UserRepository userRepository;
  private final MorseCodeUtil morseCodeUtil;

  @PostConstruct
  public void initializeLessons() {
    long count = lessonRepository.count();
    System.out.println("Checking lessons in database. Count: " + count);
    if (count == 0) {
      createDefaultLessons();
    }
  }

  private void createDefaultLessons() {
    List<Lesson> lessons = Arrays.asList(
        new Lesson(1, "Basic Letters: E, T, A",
            "Learn the most common letters in English",
            Arrays.asList("E", "T", "A"), 50, "BEGINNER"),
        new Lesson(2, "More Letters: I, N, O",
            "Continue with frequently used letters",
            Arrays.asList("I", "N", "O"), 50, "BEGINNER"),
        new Lesson(3, "Letters: S, R, H",
            "Expand your letter knowledge",
            Arrays.asList("S", "R", "H"), 50, "BEGINNER"),
        new Lesson(4, "Letters: L, D, C",
            "Learn more consonants",
            Arrays.asList("L", "D", "C"), 60, "BEGINNER"),
        new Lesson(5, "Letters: U, M, W",
            "Continue learning letters",
            Arrays.asList("U", "M", "W"), 60, "BEGINNER"),
        new Lesson(6, "Letters: F, G, Y",
            "More letters to master",
            Arrays.asList("F", "G", "Y"), 60, "BEGINNER"),
        new Lesson(7, "Letters: P, B, V",
            "Letters with similar patterns",
            Arrays.asList("P", "B", "V"), 70, "INTERMEDIATE"),
        new Lesson(8, "Letters: K, J, X",
            "Less common letters",
            Arrays.asList("K", "J", "X"), 70, "INTERMEDIATE"),
        new Lesson(9, "Letters: Q, Z",
            "Complete the alphabet",
            Arrays.asList("Q", "Z"), 70, "INTERMEDIATE"),
        new Lesson(10, "Numbers: 1, 2, 3",
            "Start learning numbers",
            Arrays.asList("1", "2", "3"), 80, "INTERMEDIATE"),
        new Lesson(11, "Numbers: 4, 5, 6",
            "Continue with numbers",
            Arrays.asList("4", "5", "6"), 80, "INTERMEDIATE"),
        new Lesson(12, "Numbers: 7, 8, 9, 0",
            "Complete the numbers",
            Arrays.asList("7", "8", "9", "0"), 90, "INTERMEDIATE"),
        new Lesson(13, "Punctuation: . , ?",
            "Basic punctuation marks",
            Arrays.asList(".", ",", "?"), 100, "ADVANCED"),
        new Lesson(14, "Punctuation: ! ' /",
            "More punctuation",
            Arrays.asList("!", "'", "/"), 100, "ADVANCED"),
        new Lesson(15, "Special: ( ) &",
            "Special characters",
            Arrays.asList("(", ")", "&"), 110, "ADVANCED"),
        new Lesson(16, "Special: : ; =",
            "More special characters",
            Arrays.asList(":", ";", "="), 110, "ADVANCED"),
        new Lesson(17, "Special: + - _",
            "Mathematical symbols",
            Arrays.asList("+", "-", "_"), 120, "ADVANCED"),
        new Lesson(18, "Special: \" $ @",
            "Final special characters",
            Arrays.asList("\"", "$", "@"), 150, "ADVANCED")
    );

    lessonRepository.saveAll(lessons);
    System.out.println("Created " + lessons.size() + " default lessons");
  }

  public List<Lesson> getAllLessons() {
    return lessonRepository.findAllByOrderByLessonNumberAsc();
  }

  public Optional<Lesson> getLessonByNumber(int lessonNumber) {
    return lessonRepository.findByLessonNumber(lessonNumber);
  }

  public boolean isLessonUnlocked(User user, int lessonNumber) {
    System.out.println("Checking if lesson " + lessonNumber + " is unlocked for user level " + user.getCurrentLevel());
    return lessonNumber <= user.getCurrentLevel();
  }

  public Map<String, Object> generateQuestion(Lesson lesson) {
    Map<String, Object> question = new HashMap<>();
    Random random = new Random();

    List<String> characters = lesson.getCharacters();
    String character = characters.get(random.nextInt(characters.size()));

    boolean textToMorse = random.nextBoolean();

    if (textToMorse) {
      question.put("type", "TEXT_TO_MORSE");
      question.put("question", "What is the Morse code for: " + character);
      question.put("answer", morseCodeUtil.getMorseForCharacter(character.charAt(0)));
      question.put("character", character);
    } else {
      String morse = morseCodeUtil.getMorseForCharacter(character.charAt(0));
      question.put("type", "MORSE_TO_TEXT");
      question.put("question", "What character is this Morse code: " + morse);
      question.put("answer", character);
      question.put("morse", morse);
    }

    return question;
  }

  public List<Map<String, Object>> generateLessonQuestions(int lessonNumber, int count) {
    Lesson lesson = lessonRepository.findByLessonNumber(lessonNumber)
        .orElseThrow(() -> new RuntimeException("Lesson not found"));

    List<Map<String, Object>> questions = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      questions.add(generateQuestion(lesson));
    }
    return questions;
  }

  public LessonProgress startLesson(String userId, int lessonNumber) {
    Optional<LessonProgress> existing = progressRepository
        .findByUserIdAndLessonNumber(userId, lessonNumber);

    if (existing.isPresent() && !existing.get().isCompleted()) {
      return existing.get();
    }

    LessonProgress progress = new LessonProgress(userId, lessonNumber);
    return progressRepository.save(progress);
  }

  public LessonProgress completeLesson(String userId, int lessonNumber,
                                       int correctAnswers, int totalQuestions) {
    System.out.println("========================================");
    System.out.println("LessonService.completeLesson STARTED");
    System.out.println("userId: " + userId);
    System.out.println("lessonNumber: " + lessonNumber);
    System.out.println("correctAnswers: " + correctAnswers);
    System.out.println("totalQuestions: " + totalQuestions);

    // Get the lesson to find XP reward
    Lesson lesson = lessonRepository.findByLessonNumber(lessonNumber)
        .orElseThrow(() -> new RuntimeException("Lesson not found: " + lessonNumber));

    int xpReward = lesson.getXpReward();
    System.out.println("Lesson XP reward: " + xpReward);

    // Calculate score
    int score = totalQuestions > 0 ? (int) ((double) correctAnswers / totalQuestions * 100) : 0;
    boolean passed = score >= 70;

    System.out.println("Score: " + score + "%, Passed: " + passed);

    // Get or create progress
    LessonProgress progress = progressRepository
        .findByUserIdAndLessonNumber(userId, lessonNumber)
        .orElseGet(() -> new LessonProgress(userId, lessonNumber));

    // Update progress
    progress.setUserId(userId);
    progress.setLessonNumber(lessonNumber);
    progress.setScore(score);
    progress.setTotalQuestions(totalQuestions);
    progress.setCorrectAnswers(correctAnswers);
    progress.setCompleted(passed);
    progress.setCompletedAt(LocalDateTime.now());

    int xpEarned = 0;

    if (passed) {
      // Get user from database
      User user = userRepository.findById(userId)
          .orElseThrow(() -> new RuntimeException("User not found: " + userId));

      System.out.println("User BEFORE update:");
      System.out.println("  - totalXp: " + user.getTotalXp());
      System.out.println("  - currentLevel: " + user.getCurrentLevel());
      System.out.println("  - completedLessons: " + user.getCompletedLessons());

      // Initialize completedLessons if null
      List<Integer> completed = user.getCompletedLessons();
      if (completed == null) {
        completed = new ArrayList<>();
        user.setCompletedLessons(completed);
      }

      // Check if already completed this lesson
      boolean alreadyCompleted = completed.contains(lessonNumber);
      System.out.println("Already completed this lesson: " + alreadyCompleted);

      if (!alreadyCompleted) {
        // Award XP
        xpEarned = xpReward;
        user.setTotalXp(user.getTotalXp() + xpEarned);

        // Mark lesson as completed
        completed.add(lessonNumber);
        user.setCompletedLessons(completed);

        System.out.println("Awarded " + xpEarned + " XP");
      }

      // Always unlock next level if needed
      if (lessonNumber >= user.getCurrentLevel()) {
        user.setCurrentLevel(lessonNumber + 1);
        System.out.println("Unlocked level " + user.getCurrentLevel());
      }

      // Update streak
      LocalDate today = LocalDate.now();
      LocalDate lastActivity = user.getLastActivityDate();

      if (lastActivity == null) {
        user.setCurrentStreak(1);
      } else if (lastActivity.equals(today.minusDays(1))) {
        user.setCurrentStreak(user.getCurrentStreak() + 1);
      } else if (!lastActivity.equals(today)) {
        user.setCurrentStreak(1);
      }
      // If lastActivity equals today, streak stays the same

      if (user.getCurrentStreak() > user.getLongestStreak()) {
        user.setLongestStreak(user.getCurrentStreak());
      }
      user.setLastActivityDate(today);
      user.setUpdatedAt(LocalDateTime.now());

      // SAVE USER TO DATABASE
      User savedUser = userRepository.save(user);

      System.out.println("User AFTER update (saved to DB):");
      System.out.println("  - totalXp: " + savedUser.getTotalXp());
      System.out.println("  - currentLevel: " + savedUser.getCurrentLevel());
      System.out.println("  - currentStreak: " + savedUser.getCurrentStreak());
      System.out.println("  - completedLessons: " + savedUser.getCompletedLessons());

      progress.setXpEarned(xpEarned);
    } else {
      progress.setXpEarned(0);
      System.out.println("Lesson not passed, no XP awarded");
    }

    // Save progress
    LessonProgress savedProgress = progressRepository.save(progress);
    System.out.println("Progress saved with ID: " + savedProgress.getId());
    System.out.println("LessonService.completeLesson COMPLETED");
    System.out.println("========================================");

    return savedProgress;
  }

  public List<LessonProgress> getUserProgress(String userId) {
    return progressRepository.findByUserId(userId);
  }
}