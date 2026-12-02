package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideResponse {
    private Long id;
    private Long userId;
    private Long driverId;
    private Long pickupLocationId;
    private Long dropoffLocationId;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double dropoffLatitude;
    private Double dropoffLongitude;
    private Double distanceKm;
    private String status;
    private Double estimatedFare;
    private Double fare;
    private String paymentMethod;
    private Long paymentId;
    private LocalDateTime requestTime;
    private LocalDateTime acceptedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private DriverDTO driver;
}
