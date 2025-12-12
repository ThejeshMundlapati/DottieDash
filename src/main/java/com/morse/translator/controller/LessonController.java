package com.morse.translator.controller;

import com.morse.translator.model.Lesson;
import com.morse.translator.model.LessonProgress;
import com.morse.translator.model.User;
import com.morse.translator.service.LessonService;
import com.morse.translator.service.UserService;
import com.morse.translator.util.MorseCodeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/lessons")
@RequiredArgsConstructor
public class LessonController {

  private final LessonService lessonService;
  private final UserService userService;
  private final MorseCodeUtil morseCodeUtil;

  @GetMapping
  public String lessonsPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    model.addAttribute("user", user);
    model.addAttribute("lessons", lessonService.getAllLessons());
    model.addAttribute("progress", lessonService.getUserProgress(user.getId()));

    return "lessons";
  }

  @GetMapping("/{lessonNumber}")
  public String lessonDetail(@PathVariable int lessonNumber,
                             @AuthenticationPrincipal UserDetails userDetails,
                             Model model) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    if (!lessonService.isLessonUnlocked(user, lessonNumber)) {
      return "redirect:/lessons?locked=true";
    }

    Lesson lesson = lessonService.getLessonByNumber(lessonNumber)
        .orElseThrow(() -> new RuntimeException("Lesson not found"));

    Map<String, String> characterMorse = new HashMap<>();
    for (String character : lesson.getCharacters()) {
      characterMorse.put(character, morseCodeUtil.getMorseForCharacter(character.charAt(0)));
    }

    model.addAttribute("user", user);
    model.addAttribute("lesson", lesson);
    model.addAttribute("characterMorse", characterMorse);

    return "lesson-detail";
  }

  @GetMapping("/{lessonNumber}/practice")
  public String practicePage(@PathVariable int lessonNumber,
                             @AuthenticationPrincipal UserDetails userDetails,
                             Model model) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    if (!lessonService.isLessonUnlocked(user, lessonNumber)) {
      return "redirect:/lessons?locked=true";
    }

    Lesson lesson = lessonService.getLessonByNumber(lessonNumber)
        .orElseThrow(() -> new RuntimeException("Lesson not found"));

    lessonService.startLesson(user.getId(), lessonNumber);

    model.addAttribute("user", user);
    model.addAttribute("lesson", lesson);

    return "lesson-practice";
  }

  @GetMapping("/{lessonNumber}/questions")
  @ResponseBody
  public ResponseEntity<List<Map<String, Object>>> getQuestions(
      @PathVariable int lessonNumber,
      @RequestParam(defaultValue = "10") int count) {

    List<Map<String, Object>> questions = lessonService.generateLessonQuestions(lessonNumber, count);
    return ResponseEntity.ok(questions);
  }

  @PostMapping("/{lessonNumber}/complete")
  @ResponseBody
  public ResponseEntity<Map<String, Object>> completeLesson(
      @PathVariable int lessonNumber,
      @RequestBody Map<String, Object> request,
      @AuthenticationPrincipal UserDetails userDetails) {

    Map<String, Object> response = new HashMap<>();

    try {
      System.out.println("=== COMPLETE LESSON CALLED ===");
      System.out.println("Lesson Number: " + lessonNumber);
      System.out.println("Request: " + request);
      System.out.println("User: " + userDetails.getUsername());

      User user = userService.findByUsername(userDetails.getUsername())
          .orElseThrow(() -> new RuntimeException("User not found"));

      System.out.println("User ID: " + user.getId());
      System.out.println("User current XP: " + user.getTotalXp());
      System.out.println("User current level: " + user.getCurrentLevel());

      // Parse request values safely
      int correctAnswers = 0;
      int totalQuestions = 10;

      if (request.get("correctAnswers") != null) {
        correctAnswers = ((Number) request.get("correctAnswers")).intValue();
      }
      if (request.get("totalQuestions") != null) {
        totalQuestions = ((Number) request.get("totalQuestions")).intValue();
      }

      System.out.println("Correct Answers: " + correctAnswers);
      System.out.println("Total Questions: " + totalQuestions);

      // Complete the lesson
      LessonProgress progress = lessonService.completeLesson(
          user.getId(), lessonNumber, correctAnswers, totalQuestions
      );

      System.out.println("Progress saved - Score: " + progress.getScore() + ", XP: " + progress.getXpEarned());

      // Get updated user data
      User updatedUser = userService.findById(user.getId())
          .orElseThrow(() -> new RuntimeException("User not found"));

      System.out.println("Updated User XP: " + updatedUser.getTotalXp());
      System.out.println("Updated User Level: " + updatedUser.getCurrentLevel());
      System.out.println("Updated User Streak: " + updatedUser.getCurrentStreak());

      response.put("success", true);
      response.put("passed", progress.isCompleted());
      response.put("score", progress.getScore());
      response.put("xpEarned", progress.getXpEarned());
      response.put("totalXp", updatedUser.getTotalXp());
      response.put("currentLevel", updatedUser.getCurrentLevel());
      response.put("streak", updatedUser.getCurrentStreak());
      response.put("nextLesson", lessonNumber + 1);

      System.out.println("Response: " + response);
      System.out.println("=== COMPLETE LESSON DONE ===");

    } catch (Exception e) {
      System.out.println("=== ERROR IN COMPLETE LESSON ===");
      e.printStackTrace();
      response.put("success", false);
      response.put("passed", false);
      response.put("score", 0);
      response.put("xpEarned", 0);
      response.put("error", e.getMessage());
    }

    return ResponseEntity.ok(response);
  }
}