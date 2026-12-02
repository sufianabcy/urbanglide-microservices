package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class DriverRequest {
    // Sent by UserService from the logged-in driver's token
    @NotNull(message = "User ID is required")
    private Long userId;

    @Email(message = "Invalid Email")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Name is required")
    private String name;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Contact Number")
    @NotBlank(message = "Phone is required")
    private String phone;

    @NotBlank(message = "License Number is required")
    private String licenseNumber;

    @NotBlank(message = "Vehicle details are required")
    private String vehicleDetails;
}
