package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;
import com.klef.ms.sdp.dto.DriverResponse;
import com.klef.ms.sdp.dto.RideResponse;
import com.klef.ms.sdp.feign.DriverFeignClient;
import com.klef.ms.sdp.feign.PaymentFeignClient;
import com.klef.ms.sdp.feign.RideFeignClient;

import feign.FeignException;

// TC-1 to TC-3 in the style of SOAWORKSPACE's UserServiceIntegrationTest, plus the role checks on the ride
// endpoints. Logins are real (UserService database); DriverService, RideService and PaymentService are replaced
// by mocks, so only UserService needs to run. Eureka is switched off.
//
// @Transactional: the test accounts registered in setUp() are rolled back after every test, so nothing is left
// in the database.
@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
@Transactional
public class UserServiceIntegrationTest
{
    private static final String RIDER_EMAIL = "it.rider@urbanglide.com";
    private static final String DRIVER_EMAIL = "it.driver@urbanglide.com";
    private static final String PASSWORD = "Test@123";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private RideFeignClient rideClient;
    @MockitoBean private DriverFeignClient driverClient;
    @MockitoBean private PaymentFeignClient paymentClient;

    private String riderToken;
    private Long riderId;
    private String driverToken;
    private Long driverUserId;

    // =========================================================
    // COMMON METHODS
    // Register a test account, log in, and return the JWT
    // =========================================================

    private void register(String email, String role) throws Exception
    {
        mockMvc.perform(post("/users/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\",\"role\":\"" + role + "\"}"))
                .andExpect(status().isCreated());
    }

    private MvcResult login(String email) throws Exception
    {
        return mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
    }

    private static String bearer(String token)
    {
        return "Bearer " + token;
    }

    @BeforeEach
    void setUp() throws Exception
    {
        register(RIDER_EMAIL, "RIDER");
        register(DRIVER_EMAIL, "DRIVER");

        String rider = login(RIDER_EMAIL).getResponse().getContentAsString();
        riderToken = JsonPath.read(rider, "$.token");
        riderId = ((Number) JsonPath.read(rider, "$.id")).longValue();

        String driver = login(DRIVER_EMAIL).getResponse().getContentAsString();
        driverToken = JsonPath.read(driver, "$.token");
        driverUserId = ((Number) JsonPath.read(driver, "$.id")).longValue();

        assertNotNull(riderToken, "JWT token was not generated");
        assertFalse(riderToken.isBlank(), "JWT token is empty");
    }

    private RideResponse ride(Long id, Long userId, Long driverId, String status)
    {
        RideResponse ride = new RideResponse();
        ride.setId(id);
        ride.setUserId(userId);
        ride.setDriverId(driverId);
        ride.setStatus(status);
        return ride;
    }

    private void driverProfile(Long id)
    {
        DriverResponse profile = DriverResponse.builder().id(id).status("AVAILABLE").build();
        when(driverClient.getDriverByUserId(driverUserId)).thenReturn(profile);
    }

    // =========================================================
    // TEST CASE 1 : VALID WORKFLOW
    // Login → JWT → protected API → 200
    // =========================================================

    @Test
    void testValidWorkflow() throws Exception
    {
        mockMvc.perform(get("/users/me").header("Authorization", bearer(riderToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(RIDER_EMAIL))
                .andExpect(jsonPath("$.role").value("ROLE_RIDER"));
    }

    // =========================================================
    // TEST CASE 2 : INVALID JWT → 401
    // =========================================================

    @Test
    void testInvalidJWT() throws Exception
    {
        MvcResult result = mockMvc.perform(get("/users/me").header("Authorization", "Bearer invalid.jwt.token"))
                .andReturn();
        assertEquals(401, result.getResponse().getStatus());
    }

    // =========================================================
    // TEST CASE 3 : NO JWT → 401
    // =========================================================

    @Test
    void testNoJWTToken() throws Exception
    {
        MvcResult result = mockMvc.perform(get("/users/me")).andReturn();
        assertEquals(401, result.getResponse().getStatus());
    }

    @Test
    void testWrongPasswordIsUnauthorized() throws Exception
    {
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + RIDER_EMAIL + "\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testNobodyCanRegisterAsAdmin() throws Exception
    {
        mockMvc.perform(post("/users/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"it.admin@urbanglide.com\",\"password\":\"" + PASSWORD + "\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isBadRequest());
    }

    // =========================================================
    // ROLE CHECKS ON THE RIDE ENDPOINTS
    // =========================================================

    @Test
    void testRiderBooksWithTheirOwnId() throws Exception
    {
        when(rideClient.bookRide(any())).thenReturn(ride(500L, riderId, null, "REQUESTED"));

        mockMvc.perform(post("/users/rides/book")
                        .header("Authorization", bearer(riderToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        // a userId in the body is ignored: the rider's id always comes from the token
                        .content("{\"userId\":1,\"pickupLatitude\":12.9757,\"pickupLongitude\":77.6050,"
                                + "\"dropoffLatitude\":12.9352,\"dropoffLongitude\":77.6245}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REQUESTED"));

        verify(rideClient).bookRide(argThat(r -> riderId.equals(r.getUserId())));
    }

    @Test
    void testDriverCannotBookARide() throws Exception
    {
        mockMvc.perform(post("/users/rides/book")
                        .header("Authorization", bearer(driverToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pickupLatitude\":12.97,\"pickupLongitude\":77.60,\"dropoffLatitude\":12.93,\"dropoffLongitude\":77.62}"))
                .andExpect(status().isForbidden());
        verify(rideClient, never()).bookRide(any());
    }

    @Test
    void testRiderCannotAcceptARide() throws Exception
    {
        mockMvc.perform(put("/users/rides/500/accept").header("Authorization", bearer(riderToken)))
                .andExpect(status().isForbidden());
        verify(rideClient, never()).acceptRide(any(), any());
    }

    @Test
    void testDriverAcceptsWithTheirDriverId() throws Exception
    {
        driverProfile(8L);
        when(rideClient.acceptRide(500L, 8L)).thenReturn(ride(500L, riderId, 8L, "ACCEPTED"));

        mockMvc.perform(put("/users/rides/500/accept").header("Authorization", bearer(driverToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.driverId").value(8));

        // The account id from the token was turned into the driver profile id before calling RideService
        verify(rideClient).acceptRide(500L, 8L);
    }

    @Test
    void testOnlyAdminsListAllRides() throws Exception
    {
        mockMvc.perform(get("/users/rides").header("Authorization", bearer(riderToken)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/users/rides").header("Authorization", bearer(driverToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testRiderCanOnlyViewTheirOwnRide() throws Exception
    {
        when(rideClient.getRide(500L)).thenReturn(ride(500L, riderId, null, "REQUESTED"));
        when(rideClient.getRide(501L)).thenReturn(ride(501L, riderId + 1000, null, "REQUESTED"));

        mockMvc.perform(get("/users/rides/500").header("Authorization", bearer(riderToken)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/users/rides/501").header("Authorization", bearer(riderToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testDriverCanOnlyViewRidesAssignedToThem() throws Exception
    {
        driverProfile(8L);
        when(rideClient.getRide(500L)).thenReturn(ride(500L, riderId, 8L, "ACCEPTED"));
        when(rideClient.getRide(501L)).thenReturn(ride(501L, riderId, 99L, "ACCEPTED"));

        mockMvc.perform(get("/users/rides/500").header("Authorization", bearer(driverToken)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/users/rides/501").header("Authorization", bearer(driverToken)))
                .andExpect(status().isForbidden());
    }

    // =========================================================
    // ERRORS FROM THE OTHER SERVICES
    // =========================================================

    @Test
    void testErrorFromRideServiceKeepsItsStatus() throws Exception
    {
        driverProfile(8L);
        FeignException.Conflict conflict = mock(FeignException.Conflict.class);
        when(conflict.status()).thenReturn(409);
        when(conflict.contentUTF8()).thenReturn("{\"status\":409,\"message\":\"Ride #500 was just accepted by another driver\"}");
        when(rideClient.acceptRide(500L, 8L)).thenThrow(conflict);

        mockMvc.perform(put("/users/rides/500/accept").header("Authorization", bearer(driverToken)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ride #500 was just accepted by another driver"));
    }

    @Test
    void testServiceDownIs503() throws Exception
    {
        FeignException.ServiceUnavailable down = mock(FeignException.ServiceUnavailable.class);
        when(down.status()).thenReturn(503);
        when(down.contentUTF8()).thenReturn("");
        when(rideClient.getUserRides(riderId)).thenThrow(down);

        mockMvc.perform(get("/users/rides/my").header("Authorization", bearer(riderToken)))
                .andExpect(status().isServiceUnavailable());
    }
}
