package com.klef.ms.sdp.service;
import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.dto.PaymentResponse;
import java.util.List;

public interface PaymentService {
    PaymentResponse chargeRide(PaymentRequest request);
    PaymentResponse getPaymentById(Long id);
    List<PaymentResponse> getPaymentsForRide(Long rideId);
    List<PaymentResponse> getPaymentsForUser(Long userId);
}
