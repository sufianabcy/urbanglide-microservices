package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RatingRequest {
    @NotNull(message = "Ride ID is required")
    private Long rideId;

    @NotNull(message = "Driver ID is required")
    private Long driverId;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Score is required")
    @Min(value = 1, message = "Minimum score is 1")
    @Max(value = 5, message = "Maximum score is 5")
    private Integer score;

    private String feedback;
}
