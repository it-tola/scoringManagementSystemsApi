package com.kh.rupp_dev.boukryuniversity.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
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

    @Size(min = 10 , max = 12 ,message = "Phone number must be at least 10 characters.")
    private String phoneNumber;

    @Size(min = 10 , max = 255, message = "Bio must be at least 10 characters.")
    private String bio;

    @NotBlank(message = "Password is required.")
    @Size(min = 5 , message = "Password at least must be 5 characters up.")
    private String password;

    @NotBlank(message = "Role is required.")
    @Size(min = 2 , max = 25 , message = "Role must be between 2 and 25 characters.")
    private String role;
}
