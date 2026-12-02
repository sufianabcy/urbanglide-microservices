package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.ms.sdp.entity.Ride;
import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.repository.RideRepository;

import jakarta.persistence.EntityManager;

// Runs against the real RideService database. Each test is rolled back, and ddl-auto=none keeps the
// tables unchanged. The user and driver ids below don't belong to real accounts.
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class RideRepositoryTest
{
    private static final Long TEST_RIDER = 990001L;

    @Autowired
    private RideRepository repository;

    @Autowired
    private EntityManager entityManager;

    private Ride save(RideStatus status)
    {
        return repository.saveAndFlush(Ride.builder().userId(TEST_RIDER).status(status)
                .pickupLatitude(12.9757).pickupLongitude(77.6050).dropoffLatitude(12.9352).dropoffLongitude(77.6245)
                .distanceKm(4.97).estimatedFare(133.5).paymentMethod("CASH").build());
    }

    @Test
    void testAcceptOnlyWhileRequested()
    {
        Ride ride = save(RideStatus.REQUESTED);

        // The first driver's update matches the REQUESTED ride
        assertEquals(1, repository.acceptIfRequested(ride.getId(), 990008L, LocalDateTime.now(),
                RideStatus.REQUESTED, RideStatus.ACCEPTED));
        Ride accepted = repository.findById(ride.getId()).get();
        assertEquals(RideStatus.ACCEPTED, accepted.getStatus());
        assertEquals(990008L, accepted.getDriverId());
        assertNotNull(accepted.getAcceptedAt());

        // A second driver's update matches nothing, so the first driver keeps the ride
        assertEquals(0, repository.acceptIfRequested(ride.getId(), 990009L, LocalDateTime.now(),
                RideStatus.REQUESTED, RideStatus.ACCEPTED));
        assertEquals(990008L, repository.findById(ride.getId()).get().getDriverId());
    }

    @Test
    void testFindByStatus()
    {
        Ride ride = save(RideStatus.REQUESTED);
        List<Ride> open = repository.findByStatus(RideStatus.REQUESTED);
        assertTrue(open.stream().anyMatch(r -> r.getId().equals(ride.getId())));
        assertTrue(open.stream().allMatch(r -> r.getStatus() == RideStatus.REQUESTED));
    }

    @Test
    void testFindByUserIdAndDriverId()
    {
        Ride ride = save(RideStatus.ACCEPTED);
        ride.setDriverId(990008L);
        repository.saveAndFlush(ride);

        assertTrue(repository.findByUserId(TEST_RIDER).stream().anyMatch(r -> r.getId().equals(ride.getId())));
        assertTrue(repository.findByDriverId(990008L).stream().anyMatch(r -> r.getId().equals(ride.getId())));
    }

    @Test
    void testOlderRowsWithOtherCapitalsStillLoad()
    {
        // Rows written before the status enum may say "Completed" instead of "COMPLETED"
        entityManager.createNativeQuery(
                "INSERT INTO rides (user_id, status, request_time) VALUES (:userId, 'Completed', now())")
                .setParameter("userId", 990002L)
                .executeUpdate();
        entityManager.clear();

        List<Ride> rides = repository.findByUserId(990002L);
        assertEquals(1, rides.size());
        assertEquals(RideStatus.COMPLETED, rides.get(0).getStatus());
    }
}
