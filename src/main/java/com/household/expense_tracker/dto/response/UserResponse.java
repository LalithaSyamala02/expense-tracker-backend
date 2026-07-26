package com.household.expense_tracker.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String fullname;
    private String phoneNumber;
    private String email;
    private LocalDateTime createdAt;
}
