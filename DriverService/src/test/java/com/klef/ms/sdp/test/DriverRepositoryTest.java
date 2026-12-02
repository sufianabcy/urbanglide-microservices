package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.ms.sdp.entity.Driver;
import com.klef.ms.sdp.repository.DriverRepository;

// Runs against the real DriverService database. Each test is rolled back, and ddl-auto=none keeps the
// tables unchanged. The user ids below don't belong to real accounts.
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=none")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class DriverRepositoryTest
{
    @Autowired
    private DriverRepository repository;

    private Driver save(Long userId, String status)
    {
        return repository.saveAndFlush(Driver.builder().userId(userId).name("Repo Test Driver")
                .email("repo.test." + userId + "@urbanglide.com").phone("90000" + (userId % 100000))
                .licenseNumber("REPO-TEST-" + userId).vehicleDetails("Test car").status(status).build());
    }

    @Test
    void testFindByUserId()
    {
        Driver saved = save(990001L, "AVAILABLE");

        Optional<Driver> found = repository.findByUserId(990001L);
        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
    }

    @Test
    void testFindByUnknownUserId()
    {
        assertFalse(repository.findByUserId(990999L).isPresent());
    }

    @Test
    void testBusyOnlyIfStillAvailable()
    {
        Driver driver = save(990002L, "AVAILABLE");

        // First request finds the driver AVAILABLE and changes one row
        assertEquals(1, repository.updateStatusIfCurrent(driver.getId(), "AVAILABLE", "BUSY"));
        assertEquals("BUSY", repository.findById(driver.getId()).get().getStatus());

        // A second request for another ride finds the driver BUSY and changes nothing
        assertEquals(0, repository.updateStatusIfCurrent(driver.getId(), "AVAILABLE", "BUSY"));
    }

    @Test
    void testFindByStatus()
    {
        Driver driver = save(990003L, "OFFLINE");
        assertTrue(repository.findByStatus("OFFLINE").stream().anyMatch(d -> d.getId().equals(driver.getId())));
    }
}
