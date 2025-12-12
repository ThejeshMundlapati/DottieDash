package com.morse.translator.controller;

import com.morse.translator.model.User;
import com.morse.translator.model.TranslationHistory;
import com.morse.translator.service.TranslationService;
import com.morse.translator.service.UserService;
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
@RequestMapping("/translate")
@RequiredArgsConstructor
public class TranslationController {

  private final TranslationService translationService;
  private final UserService userService;

  @GetMapping
  public String translatePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
    if (userDetails != null) {
      User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
      model.addAttribute("user", user);
      if (user != null) {
        model.addAttribute("history", translationService.getRecentHistory(user.getId()));
      }
    }
    return "translate";
  }

  @PostMapping("/text-to-morse")
  @ResponseBody
  public ResponseEntity<Map<String, Object>> textToMorse(
      @RequestBody Map<String, String> request,
      @AuthenticationPrincipal UserDetails userDetails) {

    Map<String, Object> response = new HashMap<>();
    String text = request.get("text");

    if (text == null || text.trim().isEmpty()) {
      response.put("success", false);
      response.put("error", "Please enter some text to translate");
      return ResponseEntity.badRequest().body(response);
    }

    String userId = null;
    if (userDetails != null) {
      User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
      if (user != null) userId = user.getId();
    }

    String morse = translationService.translateTextToMorse(text, userId);
    response.put("success", true);
    response.put("result", morse);
    response.put("input", text);

    return ResponseEntity.ok(response);
  }

  @PostMapping("/morse-to-text")
  @ResponseBody
  public ResponseEntity<Map<String, Object>> morseToText(
      @RequestBody Map<String, String> request,
      @AuthenticationPrincipal UserDetails userDetails) {

    Map<String, Object> response = new HashMap<>();
    String morse = request.get("morse");

    if (morse == null || morse.trim().isEmpty()) {
      response.put("success", false);
      response.put("error", "Please enter Morse code to translate");
      return ResponseEntity.badRequest().body(response);
    }

    try {
      String userId = null;
      if (userDetails != null) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user != null) userId = user.getId();
      }

      String text = translationService.translateMorseToText(morse, userId);
      response.put("success", true);
      response.put("result", text);
      response.put("input", morse);

      return ResponseEntity.ok(response);
    } catch (IllegalArgumentException e) {
      response.put("success", false);
      response.put("error", e.getMessage());
      return ResponseEntity.badRequest().body(response);
    }
  }

  @GetMapping("/history")
  @ResponseBody
  public ResponseEntity<List<TranslationHistory>> getHistory(
      @AuthenticationPrincipal UserDetails userDetails) {

    if (userDetails == null) {
      return ResponseEntity.ok(List.of());
    }

    User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
    if (user == null) {
      return ResponseEntity.ok(List.of());
    }

    return ResponseEntity.ok(translationService.getUserHistory(user.getId()));
  }

  @DeleteMapping("/history")
  @ResponseBody
  public ResponseEntity<Map<String, Object>> clearHistory(
      @AuthenticationPrincipal UserDetails userDetails) {

    Map<String, Object> response = new HashMap<>();

    if (userDetails == null) {
      response.put("success", false);
      response.put("error", "Not authenticated");
      return ResponseEntity.badRequest().body(response);
    }

    User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
    if (user != null) {
      translationService.clearUserHistory(user.getId());
    }

    response.put("success", true);
    return ResponseEntity.ok(response);
  }
}