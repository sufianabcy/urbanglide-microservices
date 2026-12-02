package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.entity.Payment;
import com.klef.ms.sdp.exception.ConflictException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.PaymentRepository;
import com.klef.ms.sdp.service.PaymentServiceImpl;

// Charging a ride, with the database replaced by a mock
@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest
{
    @Mock
    private PaymentRepository repository;

    @InjectMocks
    private PaymentServiceImpl service;

    private PaymentRequest request()
    {
        return PaymentRequest.builder().rideId(16L).userId(6L).amount(109.67).paymentMethod("UPI").build();
    }

    @Test
    void testChargeIsSavedAsCompletedWithATransactionId()
    {
        when(repository.existsByRideIdAndStatus(16L, "COMPLETED")).thenReturn(false);
        when(repository.save(any(Payment.class))).thenAnswer(call -> call.getArgument(0));

        PaymentResponse response = service.chargeRide(request());

        assertEquals("COMPLETED", response.getStatus());
        assertEquals(109.67, response.getAmount(), 0.001);
        assertEquals("UPI", response.getPaymentMethod());
        assertEquals(6L, response.getUserId());
        assertTrue(response.getTransactionId().startsWith("TXN-"));
    }

    @Test
    void testRideCannotBePaidTwice()
    {
        when(repository.existsByRideIdAndStatus(16L, "COMPLETED")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.chargeRide(request()));
        verify(repository, never()).save(any());
    }

    @Test
    void testMissingPaymentIsNotFound()
    {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getPaymentById(999L));
    }
}
