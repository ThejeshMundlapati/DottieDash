package com.morse.translator.service;

import com.morse.translator.model.User;
import com.morse.translator.repository.UserRepository;
import com.morse.translator.repository.TranslationHistoryRepository;
import com.morse.translator.repository.LessonProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final TranslationHistoryRepository historyRepository;
  private final LessonProgressRepository progressRepository;
  private final PasswordEncoder passwordEncoder;

  public User registerUser(String username, String email, String password,
                           String firstName, String lastName) {
    if (userRepository.existsByUsername(username)) {
      throw new RuntimeException("Username already exists");
    }
    if (userRepository.existsByEmail(email)) {
      throw new RuntimeException("Email already exists");
    }

    User user = new User();
    user.setUsername(username);
    user.setEmail(email);
    user.setPassword(passwordEncoder.encode(password));
    user.setFirstName(firstName);
    user.setLastName(lastName);
    user.setTotalXp(0);
    user.setCurrentLevel(1);
    user.setCurrentStreak(0);
    user.setLongestStreak(0);
    user.setCompletedLessons(new ArrayList<>());
    user.setCreatedAt(LocalDateTime.now());
    user.setUpdatedAt(LocalDateTime.now());

    User savedUser = userRepository.save(user);
    System.out.println("User registered: " + savedUser.getUsername() + " with ID: " + savedUser.getId());
    return savedUser;
  }

  public Optional<User> findByUsername(String username) {
    return userRepository.findByUsername(username);
  }

  public Optional<User> findById(String id) {
    return userRepository.findById(id);
  }

  public User updateUser(String userId, String firstName, String lastName,
                         String email, String bio) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));

    if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
      throw new RuntimeException("Email already in use");
    }

    user.setFirstName(firstName);
    user.setLastName(lastName);
    user.setEmail(email);
    user.setBio(bio);
    user.setUpdatedAt(LocalDateTime.now());

    return userRepository.save(user);
  }

  public User updateSettings(String userId, boolean soundEnabled,
                             boolean darkMode, boolean emailNotifications) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));

    user.setSoundEnabled(soundEnabled);
    user.setDarkMode(darkMode);
    user.setEmailNotifications(emailNotifications);
    user.setUpdatedAt(LocalDateTime.now());

    return userRepository.save(user);
  }

  public void deleteUser(String userId) {
    historyRepository.deleteByUserId(userId);
    progressRepository.deleteByUserId(userId);
    userRepository.deleteById(userId);
  }

  public User addXpToUser(String userId, int xp) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));
    user.addXp(xp);
    user.updateStreak();
    return userRepository.save(user);
  }

  public User completeLesson(String userId, int lessonNumber, int xp) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));

    System.out.println("UserService.completeLesson - Before: XP=" + user.getTotalXp() + ", Level=" + user.getCurrentLevel());

    // Initialize completedLessons if null
    if (user.getCompletedLessons() == null) {
      user.setCompletedLessons(new ArrayList<>());
    }

    // Check if already completed
    if (!user.getCompletedLessons().contains(lessonNumber)) {
      user.getCompletedLessons().add(lessonNumber);
      user.setTotalXp(user.getTotalXp() + xp);
    }

    // Update level
    if (lessonNumber >= user.getCurrentLevel()) {
      user.setCurrentLevel(lessonNumber + 1);
    }

    // Update streak
    user.updateStreak();
    user.setUpdatedAt(LocalDateTime.now());

    User savedUser = userRepository.save(user);
    System.out.println("UserService.completeLesson - After: XP=" + savedUser.getTotalXp() + ", Level=" + savedUser.getCurrentLevel());

    return savedUser;
  }

  public List<User> getLeaderboard() {
    return userRepository.findAllByOrderByTotalXpDesc();
  }

  public List<User> getTopUsers(int limit) {
    return userRepository.findTop10ByOrderByTotalXpDesc();
  }

  public void changePassword(String userId, String oldPassword, String newPassword) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new RuntimeException("User not found"));

    if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
      throw new RuntimeException("Current password is incorrect");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    user.setUpdatedAt(LocalDateTime.now());
    userRepository.save(user);
  }
}