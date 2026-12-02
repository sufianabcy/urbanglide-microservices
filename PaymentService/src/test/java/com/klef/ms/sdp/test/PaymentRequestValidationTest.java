package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.klef.ms.sdp.dto.PaymentRequest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

// The checks on a charge request, in the style of SOAWORKSPACE's JunitTestingDemo PaymentServiceTest:
// valid, negative, zero and missing fields
public class PaymentRequestValidationTest
{
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp()
    {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown()
    {
        factory.close();
    }

    private PaymentRequest request(Double amount, String method)
    {
        return PaymentRequest.builder().rideId(16L).userId(6L).amount(amount).paymentMethod(method).build();
    }

    private Set<ConstraintViolation<PaymentRequest>> check(PaymentRequest request)
    {
        return validator.validate(request);
    }

    private void assertOnlyFieldFails(Set<ConstraintViolation<PaymentRequest>> violations, String field)
    {
        assertEquals(1, violations.size(), violations.toString());
        assertEquals(field, violations.iterator().next().getPropertyPath().toString());
    }

    @Test
    void testValidPayment()
    {
        assertTrue(check(request(109.67, "UPI")).isEmpty());
        assertTrue(check(request(1.0, "CASH")).isEmpty());
    }

    @Test
    void testNegativeAmount()
    {
        assertOnlyFieldFails(check(request(-5.0, "CARD")), "amount");
    }

    @Test
    void testZeroAmount()
    {
        assertOnlyFieldFails(check(request(0.0, "CARD")), "amount");
    }

    @Test
    void testMissingAmount()
    {
        assertOnlyFieldFails(check(request(null, "CARD")), "amount");
    }

    @Test
    void testMissingPaymentMethod()
    {
        assertOnlyFieldFails(check(request(100.0, null)), "paymentMethod");
    }

    @Test
    void testUnknownPaymentMethod()
    {
        assertOnlyFieldFails(check(request(100.0, "BITCOIN")), "paymentMethod");
    }

    @Test
    void testMissingRideAndUser()
    {
        PaymentRequest request = PaymentRequest.builder().amount(100.0).paymentMethod("CARD").build();
        assertEquals(2, check(request).size());
    }
}
