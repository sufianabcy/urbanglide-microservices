package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.dto.DriverRequest;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.entity.Driver;
import com.klef.ms.sdp.exception.ConflictException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.DriverRepository;
import com.klef.ms.sdp.service.DriverServiceImpl;

// Driver profiles and status changes, with the database replaced by a mock
@ExtendWith(MockitoExtension.class)
public class DriverServiceTest
{
    @Mock
    private DriverRepository repository;

    @InjectMocks
    private DriverServiceImpl service;

    private Driver driver;

    @BeforeEach
    void setUp()
    {
        driver = Driver.builder().id(8L).userId(7L).name("Test Driver").email("driver.test@urbanglide.com")
                .phone("9876500001").licenseNumber("TEST-DL-0001").status("AVAILABLE").build();
        lenient().when(repository.findById(8L)).thenReturn(Optional.of(driver));
        lenient().when(repository.save(any(Driver.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void testNewProfileStartsAvailable()
    {
        DriverRequest request = new DriverRequest();
        request.setUserId(70L);
        request.setEmail("new.driver@urbanglide.com");
        request.setName("New Driver");
        request.setPhone("9876500002");
        request.setLicenseNumber("TEST-DL-0002");
        request.setVehicleDetails("Blue sedan");
        when(repository.findByUserId(70L)).thenReturn(Optional.empty());

        DriverResponse response = service.addDriver(request);

        assertEquals("AVAILABLE", response.getStatus());
        assertEquals("new.driver@urbanglide.com", response.getEmail());
    }

    @Test
    void testOneProfilePerAccount()
    {
        DriverRequest request = new DriverRequest();
        request.setUserId(7L);
        when(repository.findByUserId(7L)).thenReturn(Optional.of(driver));

        assertThrows(ConflictException.class, () -> service.addDriver(request));
        verify(repository, never()).save(any());
    }

    @Test
    void testMarkBusyOnlyWhenStillAvailable()
    {
        when(repository.updateStatusIfCurrent(8L, "AVAILABLE", "BUSY")).thenReturn(1);
        service.updateStatus(8L, "BUSY", "AVAILABLE");
        verify(repository).updateStatusIfCurrent(8L, "AVAILABLE", "BUSY");
    }

    @Test
    void testBusyDriverCannotBeGivenAnotherRide()
    {
        driver.setStatus("BUSY");
        // The one-statement update changes no rows, because the driver is not AVAILABLE
        when(repository.updateStatusIfCurrent(8L, "AVAILABLE", "BUSY")).thenReturn(0);

        assertThrows(ConflictException.class, () -> service.updateStatus(8L, "BUSY", "AVAILABLE"));
    }

    @Test
    void testStatusIsCaseInsensitive()
    {
        DriverResponse response = service.updateStatus(8L, "offline", null);
        assertEquals("OFFLINE", response.getStatus());
    }

    @Test
    void testUnknownStatusIsRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> service.updateStatus(8L, "FLYING", null));
    }

    @Test
    void testMissingDriverIsNotFound()
    {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getDriverById(999L));
    }

    @Test
    void testAccountWithoutProfileIsNotFound()
    {
        when(repository.findByUserId(55L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getDriverByUserId(55L));
    }
}
