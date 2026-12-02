package com.klef.ms.sdp.dto;

import lombok.Data;

@Data
public class PaymentDTO {
    private Long id;
    private Long rideId;
    private Long userId;
    private Double amount;
    private String paymentMethod;
    private String status;
    private String transactionId;
}
