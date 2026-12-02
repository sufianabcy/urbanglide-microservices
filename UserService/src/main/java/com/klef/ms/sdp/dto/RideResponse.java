package com.klef.ms.sdp.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RideResponse {
    private Long id;
    private Long userId;
    private Long driverId;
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
}
