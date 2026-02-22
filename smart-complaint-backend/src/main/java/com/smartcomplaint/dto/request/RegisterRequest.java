package com.smartcomplaint.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    @Size(min = 6)
    @NotBlank
    private String password;

    // Role is NOT accepted from public register endpoint.
    // Public registration always creates CITIZEN.
    // Admin uses a separate endpoint to create ADMIN/OFFICER users.
}
