package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.dto.PaymentDTO;
import com.klef.ms.sdp.dto.RideRequest;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.entity.Ride;
import com.klef.ms.sdp.entity.RideStatus;
import com.klef.ms.sdp.exception.ConflictException;
import com.klef.ms.sdp.exception.ForbiddenException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.exception.ServiceUnavailableException;
import com.klef.ms.sdp.feign.DriverFeignClient;
import com.klef.ms.sdp.feign.NotificationFeignClient;
import com.klef.ms.sdp.repository.RideRepository;
import com.klef.ms.sdp.service.DriverStatusClient;
import com.klef.ms.sdp.service.FareService;
import com.klef.ms.sdp.service.PaymentClient;
import com.klef.ms.sdp.service.RideServiceImpl;

import feign.FeignException;

// The ride flow in RideService, with the database, DriverService and PaymentService replaced by mocks
@ExtendWith(MockitoExtension.class)
public class RideServiceTest
{
    @Mock private RideRepository repository;
    @Mock private FareService fareService;
    @Mock private DriverFeignClient driverClient;
    @Mock private DriverStatusClient driverStatusClient;
    @Mock private PaymentClient paymentClient;
    @Mock private NotificationFeignClient notificationClient;

    @InjectMocks
    private RideServiceImpl service;

    @BeforeEach
    void setUp()
    {
        lenient().when(repository.save(any(Ride.class))).thenAnswer(call -> call.getArgument(0));
    }

    private Ride ride(Long id, RideStatus status, Long driverId)
    {
        Ride ride = Ride.builder().id(id).userId(6L).driverId(driverId).status(status)
                .distanceKm(5.0).paymentMethod("UPI").build();
        when(repository.findById(id)).thenReturn(Optional.of(ride));
        return ride;
    }

    // ---- Booking ----

    @Test
    void testBookingCalculatesDistanceAndEstimatedFare()
    {
        RideRequest request = new RideRequest();
        request.setUserId(6L);
        request.setPickupLatitude(12.9757);
        request.setPickupLongitude(77.6050);
        request.setDropoffLatitude(12.9352);
        request.setDropoffLongitude(77.6245);
        when(fareService.calculateFare(anyDouble(), anyDouble())).thenReturn(133.499);

        RideResponse response = service.requestRide(request);

        assertEquals("REQUESTED", response.getStatus());
        assertEquals(4.97, response.getDistanceKm(), 0.01); // MG Road to Koramangala, straight line
        assertEquals(133.5, response.getEstimatedFare(), 0.001); // rounded to 2 decimals
        assertEquals("CASH", response.getPaymentMethod()); // default when none is chosen
    }

    @Test
    void testMissingRideIsNotFound()
    {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getRideById(999L));
    }

    // ---- Accepting (Ride -> Driver) ----

    @Test
    void testAcceptMarksTheDriverBusy()
    {
        ride(1L, RideStatus.REQUESTED, null);
        when(repository.acceptIfRequested(eq(1L), eq(8L), any(LocalDateTime.class), eq(RideStatus.REQUESTED), eq(RideStatus.ACCEPTED)))
                .thenReturn(1);

        service.acceptRide(1L, 8L);

        verify(driverStatusClient).markBusy(8L);
    }

    @Test
    void testAcceptingARideThatIsNotOpenIsRefused()
    {
        ride(1L, RideStatus.ACCEPTED, 8L);
        assertThrows(ConflictException.class, () -> service.acceptRide(1L, 9L));
        verify(driverStatusClient, never()).markBusy(any());
    }

    @Test
    void testTwoDriversAcceptingAtOnceOnlyOneWins()
    {
        ride(1L, RideStatus.REQUESTED, null);
        // The other driver's update got there first, so this one changes no rows
        when(repository.acceptIfRequested(eq(1L), eq(9L), any(LocalDateTime.class), eq(RideStatus.REQUESTED), eq(RideStatus.ACCEPTED)))
                .thenReturn(0);

        assertThrows(ConflictException.class, () -> service.acceptRide(1L, 9L));
    }

    @Test
    void testBusyDriverCannotAccept()
    {
        ride(1L, RideStatus.REQUESTED, null);
        when(repository.acceptIfRequested(eq(1L), eq(8L), any(LocalDateTime.class), eq(RideStatus.REQUESTED), eq(RideStatus.ACCEPTED)))
                .thenReturn(1);
        doThrow(mock(FeignException.Conflict.class)).when(driverStatusClient).markBusy(8L);

        ConflictException e = assertThrows(ConflictException.class, () -> service.acceptRide(1L, 8L));
        assertTrue(e.getMessage().contains("not available"));
    }

    // ---- Starting and cancelling ----

    @Test
    void testOnlyTheAssignedDriverCanStart()
    {
        ride(1L, RideStatus.ACCEPTED, 8L);
        assertThrows(ForbiddenException.class, () -> service.startRide(1L, 9L));
    }

    @Test
    void testOnlyTheRiderCanCancel()
    {
        ride(1L, RideStatus.REQUESTED, null);
        assertThrows(ForbiddenException.class, () -> service.cancelRide(1L, 99L));
    }

    @Test
    void testCannotCancelARideInProgress()
    {
        ride(1L, RideStatus.IN_PROGRESS, 8L);
        assertThrows(ConflictException.class, () -> service.cancelRide(1L, 6L));
    }

    @Test
    void testCancellingAnAcceptedRideFreesTheDriver()
    {
        ride(1L, RideStatus.ACCEPTED, 8L);
        RideResponse response = service.cancelRide(1L, 6L);
        assertEquals("CANCELLED", response.getStatus());
        verify(driverStatusClient).markAvailable(8L);
    }

    // ---- Completing (Ride -> Payment -> Driver) ----

    @Test
    void testCompletingChargesTheFareAndFreesTheDriver()
    {
        Ride ride = ride(1L, RideStatus.IN_PROGRESS, 8L);
        ride.setStartedAt(LocalDateTime.now().minusMinutes(15));
        when(fareService.calculateFare(eq(5.0), anyDouble())).thenReturn(140.0);
        PaymentDTO payment = new PaymentDTO();
        payment.setId(40L);
        when(paymentClient.charge(any())).thenReturn(payment);

        RideResponse response = service.completeRide(1L, 8L);

        assertEquals("PAID", response.getStatus());
        assertEquals(140.0, response.getFare(), 0.001);
        assertEquals(40L, response.getPaymentId());
        assertNotNull(response.getCompletedAt());
        verify(driverStatusClient).markAvailable(8L);
    }

    @Test
    void testPaymentServiceDownLeavesTheRideCompleted()
    {
        ride(1L, RideStatus.IN_PROGRESS, 8L);
        when(fareService.calculateFare(eq(5.0), anyDouble())).thenReturn(110.0);
        when(paymentClient.charge(any())).thenThrow(new ServiceUnavailableException("PaymentService is unavailable"));

        RideResponse response = service.completeRide(1L, 8L);

        assertEquals("COMPLETED", response.getStatus()); // can be paid later with PUT /rides/{id}/pay
        verify(driverStatusClient).markAvailable(8L);   // the ride is over, so the driver is free either way
    }

    @Test
    void testOnlyACompletedRideCanBePaid()
    {
        ride(1L, RideStatus.IN_PROGRESS, 8L);
        assertThrows(ConflictException.class, () -> service.payRide(1L, 6L));
    }
}
