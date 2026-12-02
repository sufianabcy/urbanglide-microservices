package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Body sent to RideService POST /rides/add
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideRequest {
    private Long userId;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double dropoffLatitude;
    private Double dropoffLongitude;
    private String paymentMethod;
}
