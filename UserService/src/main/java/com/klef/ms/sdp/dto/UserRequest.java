package com.klef.ms.sdp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserRequest {
    @Email(message = "Invalid Email")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Role is required")
    @Pattern(regexp = "RIDER|DRIVER", message = "Role must be RIDER or DRIVER")
    @Schema(
        description = "User role",
        allowableValues = {"RIDER", "DRIVER"},
        example = "RIDER"
    )
    private String role;
}
