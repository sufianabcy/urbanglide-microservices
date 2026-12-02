package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

// What a logged-in driver sends; their userId and email are added from the token
@Data
public class DriverProfileRequest {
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
