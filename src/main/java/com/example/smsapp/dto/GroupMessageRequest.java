package com.example.smsapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GroupMessageRequest {
    @NotNull(message = "Group ID is required")
    private Long groupId;

    @NotBlank(message = "Message content is required")
    private String message;
}
