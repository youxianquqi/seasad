package com.solo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 64, message = "Password length must be 6-64")
    private String password;

    @NotBlank(message = "Nickname is required")
    @Size(max = 128, message = "Nickname length must not exceed 128")
    private String nickname;

    @NotBlank(message = "Role is required")
    private String role; // student, organization

    @Size(max = 128, message = "School length must not exceed 128")
    private String school; // for students

    @Size(max = 64, message = "Org type length must not exceed 64")
    private String orgType; // for organizations: enterprise, government, ngo, celebrity
}
