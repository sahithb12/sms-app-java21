package com.example.smsapp.controller;

import com.example.smsapp.dto.UserRegistrationRequest;
import com.example.smsapp.entity.UserAccount;
import com.example.smsapp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // For frontend integration
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserAccount> create(@Valid @RequestBody UserRegistrationRequest req) {
        return ResponseEntity.ok(userService.registerUser(req));
    }

    @GetMapping
    public ResponseEntity<List<UserAccount>> list() {
        System.out.println("Get All User API called");
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserAccount> get(@PathVariable("id") Long id) {
        UserAccount user = userService.getAllUsers().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user);
    }
}
