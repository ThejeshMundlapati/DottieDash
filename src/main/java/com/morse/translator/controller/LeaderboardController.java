package com.morse.translator.controller;

import com.morse.translator.model.User;
import com.morse.translator.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

  private final UserService userService;

  @GetMapping
  public String leaderboardPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
    User currentUser = userService.findByUsername(userDetails.getUsername())
        .orElseThrow(() -> new RuntimeException("User not found"));

    List<User> leaderboard = userService.getLeaderboard();

    int currentUserRank = 0;
    for (int i = 0; i < leaderboard.size(); i++) {
      if (leaderboard.get(i).getId().equals(currentUser.getId())) {
        currentUserRank = i + 1;
        break;
      }
    }

    model.addAttribute("user", currentUser);
    model.addAttribute("leaderboard", leaderboard);
    model.addAttribute("currentUserRank", currentUserRank);

    return "leaderboard";
  }
}