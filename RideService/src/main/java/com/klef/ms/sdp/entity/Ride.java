package com.klef.ms.sdp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "rides")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ride {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    private Long driverId;

    // Optional saved places from LocationService; the coordinates below are what the fare uses
    private Long pickupLocationId;

    private Long dropoffLocationId;

    private Double pickupLatitude;

    private Double pickupLongitude;

    private Double dropoffLatitude;

    private Double dropoffLongitude;

    private Double distanceKm;

    @Convert(converter = RideStatusConverter.class)
    @Column(nullable = false, length = 20)
    private RideStatus status;

    private Double estimatedFare; // at booking, from distance and an estimated time

    private Double fare; // final, from distance and the real time between start and completion

    @Column(length = 10)
    private String paymentMethod; // CARD, UPI, WALLET or CASH, chosen at booking

    private Long paymentId; // PaymentService payment, once the fare is charged

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime requestTime = LocalDateTime.now();

    private LocalDateTime acceptedAt;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;
}
