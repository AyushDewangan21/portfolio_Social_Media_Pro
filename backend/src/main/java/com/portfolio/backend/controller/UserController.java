package com.portfolio.backend.controller;

import com.portfolio.backend.dto.UserDTO;
import com.portfolio.backend.dto.UserProfileDTO;
import com.portfolio.backend.security.UserPrincipal;
import com.portfolio.backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers(@AuthenticationPrincipal UserPrincipal currentUser) {
        Long currentUserId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(userService.getAllUsers(currentUserId));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser(@AuthenticationPrincipal UserPrincipal currentUser) {
        UserProfileDTO profile = userService.getUserProfile(currentUser.getUsername(), currentUser.getId());
        return ResponseEntity.ok(profile.getUser());
    }

    @GetMapping("/{username}")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable String username,
                                                          @AuthenticationPrincipal UserPrincipal currentUser) {
        Long currentUserId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(userService.getUserProfile(username, currentUserId));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserDTO> updateProfile(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @RequestBody Map<String, String> body) {
        String fullName = body.get("fullName");
        String bio = body.get("bio");
        String avatarUrl = body.get("avatarUrl");
        return ResponseEntity.ok(userService.updateUserProfile(currentUser.getId(), fullName, bio, avatarUrl));
    }
}
