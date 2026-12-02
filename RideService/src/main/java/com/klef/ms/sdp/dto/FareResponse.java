package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FareResponse {
    private Long id;
    private Double baseFare;
    private Double perKmRate;
    private Double perMinuteRate;
    private Double surgeMultiplier;
}
