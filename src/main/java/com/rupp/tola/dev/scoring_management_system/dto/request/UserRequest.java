package com.rupp.tola.dev.scoring_management_system.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRequest {

    @NotBlank(message = "Full name is required.")
    @Size(min = 2 , max = 25 , message = "Full name must be between 2 and 25 characters.")
    private String fullName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Email must be valid.")
    @Size(min = 5 , max = 100 , message = "Email must be between 5 and 100 characters.")
    private String email;

    private String gender;

    @NotBlank(message = "Password is required.")
    @Size(min = 5 , message = "Password at least must be 5 characters up.")
    private String password;

    @NotBlank(message = "Role is required.")
    @Size(min = 2 , max = 25 , message = "Role must be between 2 and 25 characters.")
    private String role;
}
