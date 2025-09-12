package com.example.smsapp.controller;

import com.example.smsapp.dto.UserRegistrationRequest;
import com.example.smsapp.entity.GroupMembership;
import com.example.smsapp.entity.UserAccount;
import com.example.smsapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // For frontend integration
public class AuthController {
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserAccount> register(@Valid @RequestBody UserRegistrationRequest request) {
        UserAccount user = userService.registerUser(request);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserAccount>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/users/pending")
    public ResponseEntity<List<UserAccount>> getPendingUsers() {
        return ResponseEntity.ok(userService.getUsersByStatus(UserAccount.UserStatus.PENDING));
    }

    @PostMapping("/users/{userId}/approve")
    public ResponseEntity<UserAccount> approveUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.approveUser(userId));
    }

    @PostMapping("/users/{userId}/reject")
    public ResponseEntity<UserAccount> rejectUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.rejectUser(userId));
    }

    @PostMapping("/users/{userId}/assign-group/{groupId}")
    public ResponseEntity<GroupMembership> assignUserToGroup(
            @PathVariable Long userId,
            @PathVariable Long groupId) {
        return ResponseEntity.ok(userService.assignUserToGroup(userId, groupId));
    }
}
