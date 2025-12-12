package com.morse.translator.controller;

import com.morse.translator.model.User;
import com.morse.translator.service.UserService;
import com.morse.translator.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class HomeController {

  private final UserService userService;
  private final LessonService lessonService;

  @GetMapping("/")
  public String home() {
    return "redirect:/dashboard";
  }

  @GetMapping("/login")
  public String login() {
    return "login";
  }

  @GetMapping("/register")
  public String registerForm() {
    return "register";
  }

  @PostMapping("/register")
  public String register(@RequestParam String username,
                         @RequestParam String email,
                         @RequestParam String password,
                         @RequestParam String firstName,
                         @RequestParam String lastName,
                         Model model) {
    try {
      userService.registerUser(username, email, password, firstName, lastName);
      return "redirect:/login?registered";
    } catch (RuntimeException e) {
      model.addAttribute("error", e.getMessage());
      return "register";
    }
  }

  @GetMapping("/dashboard")
  public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    model.addAttribute("user", user);
    model.addAttribute("lessons", lessonService.getAllLessons());
    model.addAttribute("progress", lessonService.getUserProgress(user.getId()));

    return "dashboard";
  }
}