package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FareRequest {
    @NotNull(message = "Base fare is required")
    private Double baseFare;

    @NotNull(message = "Per KM rate is required")
    private Double perKmRate;

    @NotNull(message = "Per minute rate is required")
    private Double perMinuteRate;

    @NotNull(message = "Surge multiplier is required")
    private Double surgeMultiplier;
}
