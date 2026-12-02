package com.klef.ms.sdp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "fares")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fare {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Builder.Default
    private Double baseFare = 50.0;

    @Column(nullable = false)
    @Builder.Default
    private Double perKmRate = 12.0;

    @Column(nullable = false)
    @Builder.Default
    private Double perMinuteRate = 2.0;

    @Column(nullable = false)
    @Builder.Default
    private Double surgeMultiplier = 1.0;
}
