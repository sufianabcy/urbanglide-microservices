package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.ms.sdp.entity.Payment;
import com.klef.ms.sdp.repository.PaymentRepository;

// Runs against the real PaymentService database. Each test is rolled back, and ddl-auto=none keeps the
// tables unchanged. The ride and user ids below don't belong to real rides or accounts.
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class PaymentRepositoryTest
{
    @Autowired
    private PaymentRepository repository;

    private Payment save(Long rideId, Long userId, String status)
    {
        return repository.saveAndFlush(Payment.builder().rideId(rideId).userId(userId).amount(109.67)
                .paymentMethod("UPI").status(status).transactionId("TXN-REPO-TEST").build());
    }

    @Test
    void testAlreadyPaidCheck()
    {
        save(990001L, 990006L, "COMPLETED");

        assertTrue(repository.existsByRideIdAndStatus(990001L, "COMPLETED"));
        assertFalse(repository.existsByRideIdAndStatus(990002L, "COMPLETED"));
    }

    @Test
    void testPendingPaymentDoesNotCountAsPaid()
    {
        save(990003L, 990006L, "PENDING");
        assertFalse(repository.existsByRideIdAndStatus(990003L, "COMPLETED"));
    }

    @Test
    void testFindByRideIdAndUserId()
    {
        Payment saved = save(990004L, 990007L, "COMPLETED");

        assertEquals(1, repository.findByRideId(990004L).size());
        assertTrue(repository.findByUserId(990007L).stream().anyMatch(p -> p.getId().equals(saved.getId())));
    }
}
