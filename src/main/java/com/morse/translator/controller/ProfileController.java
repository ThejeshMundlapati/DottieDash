package com.morse.translator.controller;

import com.morse.translator.model.User;
import com.morse.translator.service.UserService;
import com.morse.translator.service.TranslationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

  private final UserService userService;
  private final TranslationService translationService;

  @GetMapping
  public String profilePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    model.addAttribute("user", user);
    model.addAttribute("history", translationService.getRecentHistory(user.getId()));

    return "profile";
  }

  @GetMapping("/edit")
  public String editProfilePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    model.addAttribute("user", user);
    return "profile-edit";
  }

  @PostMapping("/update")
  public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                              @RequestParam String firstName,
                              @RequestParam String lastName,
                              @RequestParam String email,
                              @RequestParam(required = false) String bio,
                              RedirectAttributes redirectAttributes) {
    try {
      User user = userService.findByUsername(userDetails.getUsername())
          .orElseThrow(() -> new RuntimeException("User not found"));

      userService.updateUser(user.getId(), firstName, lastName, email, bio);
      redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
      return "redirect:/profile";
    } catch (RuntimeException e) {
      redirectAttributes.addFlashAttribute("error", e.getMessage());
      return "redirect:/profile/edit";
    }
  }

  @GetMapping("/settings")
  public String settingsPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    model.addAttribute("user", user);
    return "settings";
  }

  @PostMapping("/settings")
  public String updateSettings(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam(defaultValue = "false") boolean soundEnabled,
                               @RequestParam(defaultValue = "false") boolean darkMode,
                               @RequestParam(defaultValue = "false") boolean emailNotifications,
                               RedirectAttributes redirectAttributes) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    userService.updateSettings(user.getId(), soundEnabled, darkMode, emailNotifications);
    redirectAttributes.addFlashAttribute("success", "Settings updated successfully!");

    return "redirect:/profile/settings";
  }

  @GetMapping("/change-password")
  public String changePasswordPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    model.addAttribute("user", user);
    return "change-password";
  }

  @PostMapping("/change-password")
  public String changePassword(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam String currentPassword,
                               @RequestParam String newPassword,
                               @RequestParam String confirmPassword,
                               RedirectAttributes redirectAttributes) {
    try {
      if (!newPassword.equals(confirmPassword)) {
        redirectAttributes.addFlashAttribute("error", "New passwords do not match");
        return "redirect:/profile/change-password";
      }

      User user = userService.findByUsername(userDetails.getUsername())
          .orElseThrow(() -> new RuntimeException("User not found"));

      userService.changePassword(user.getId(), currentPassword, newPassword);
      redirectAttributes.addFlashAttribute("success", "Password changed successfully!");

      return "redirect:/profile";
    } catch (RuntimeException e) {
      redirectAttributes.addFlashAttribute("error", e.getMessage());
      return "redirect:/profile/change-password";
    }
  }

  @PostMapping("/delete")
  public String deleteAccount(@AuthenticationPrincipal UserDetails userDetails) {
    User user = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    userService.deleteUser(user.getId());
    return "redirect:/login?deleted";
  }
}