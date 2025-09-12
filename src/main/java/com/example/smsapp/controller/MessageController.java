package com.example.smsapp.controller;

import com.example.smsapp.dto.GroupMessageRequest;
import com.example.smsapp.dto.SingleMessageRequest;
import com.example.smsapp.entity.Message;
import com.example.smsapp.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // For frontend integration
public class MessageController {
    private final MessageService messageService;

    @PostMapping("/single")
    public ResponseEntity<Message> sendSingleMessage(@Valid @RequestBody SingleMessageRequest request) {
        return ResponseEntity.ok(messageService.sendSingleMessage(request));
    }

    @PostMapping("/group")
    public ResponseEntity<Message> sendGroupMessage(@Valid @RequestBody GroupMessageRequest request) {
        return ResponseEntity.ok(messageService.sendGroupMessage(request));
    }

    @GetMapping
    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.ok(messageService.getAllMessages());
    }

    @GetMapping("/single")
    public ResponseEntity<List<Message>> getSingleMessages() {
        return ResponseEntity.ok(messageService.getSingleMessages());
    }

    @GetMapping("/group")
    public ResponseEntity<List<Message>> getGroupMessages() {
        return ResponseEntity.ok(messageService.getGroupMessages());
    }
}
