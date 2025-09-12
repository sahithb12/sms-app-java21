package com.example.smsapp.dto;

import jakarta.validation.constraints.NotNull;

public record AssignUserToGroupRequest(
        @NotNull Long userId
) {}
