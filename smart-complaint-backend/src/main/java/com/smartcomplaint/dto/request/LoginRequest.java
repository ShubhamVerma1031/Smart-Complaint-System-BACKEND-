package com.smartcomplaint.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    @Email
    @NotBlank  // FIX: was missing, allowed empty email to reach DB query
    private String email;

    @NotBlank
    private String password;
}
