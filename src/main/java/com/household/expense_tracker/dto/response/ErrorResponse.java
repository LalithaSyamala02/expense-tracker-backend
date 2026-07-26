package com.household.expense_tracker.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashMap;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse {

    private LocalDateTime timestamp;

    private int statusCode;

    private String message;

    HashMap<String,String> errors;

    private String path;

    public ErrorResponse(LocalDateTime now, int value, String message,String path) {
    }
}

