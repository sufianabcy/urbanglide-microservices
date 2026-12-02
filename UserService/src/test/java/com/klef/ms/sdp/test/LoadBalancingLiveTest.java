package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

// TC-4 and TC-5 from SOAWORKSPACE's UserServiceIntegrationTest, against the real running system:
//
//   UserService → OpenFeign → Eureka → LoadBalancer → DriverService instance
//
// They need Eureka, DriverService (2 instances: ports 9001 and 9011) and the test driver account
// driver.test@urbanglide.com with its driver profile, so they only run when asked for:
//
//   mvn test -Dtest=LoadBalancingLiveTest -Dlive=true
//
// TC-5 setup, as in SOAWORKSPACE: stop ONE DriverService instance, wait for Eureka to drop it
// (about 90 seconds with the default settings), then run the tests again.
@SpringBootTest
@AutoConfigureMockMvc
@EnabledIfSystemProperty(named = "live", matches = "true")
public class LoadBalancingLiveTest
{
    private static final String DRIVER_EMAIL = "driver.test@urbanglide.com";
    private static final String DRIVER_PASSWORD = "Driver@123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DiscoveryClient discoveryClient;

    private String getJWTToken() throws Exception
    {
        MvcResult result = mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + DRIVER_EMAIL + "\",\"password\":\"" + DRIVER_PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String token = JsonPath.read(result.getResponse().getContentAsString(), "$.token");
        assertNotNull(token, "JWT token was not generated");
        return token;
    }

    private List<ServiceInstance> printInstances(String serviceId)
    {
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceId);
        System.out.println(serviceId + " instances registered in Eureka:");
        for (ServiceInstance instance : instances)
        {
            System.out.println("  " + instance.getInstanceId() + " → " + instance.getUri());
        }
        return instances;
    }

    // =========================================================
    // TEST CASE 4 : LOAD BALANCING
    // At least two DriverService instances, and every call through Feign succeeds
    // =========================================================

    @Test
    void testLoadBalancing() throws Exception
    {
        List<ServiceInstance> instances = printInstances("DriverService");
        assertTrue(instances.size() >= 2, "At least two DriverService instances must be running");

        String token = getJWTToken();
        for (int i = 1; i <= 10; i++)
        {
            // UserService looks up the driver's profile in DriverService through Feign on every call
            MvcResult result = mockMvc.perform(get("/users/drivers/me").header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andReturn();
            System.out.println("Request " + i + " : " + result.getResponse().getStatus());
        }
        System.out.println("TC-4 COMPLETED : requests went UserService → Feign → Eureka → LoadBalancer → DriverService");
    }

    // =========================================================
    // TEST CASE 5 : INSTANCE FAILURE
    // After one instance is stopped (and Eureka has dropped it), the remaining one still answers
    // =========================================================

    @Test
    void testServiceDiscoveryFailure() throws Exception
    {
        List<ServiceInstance> instances = printInstances("DriverService");
        assertTrue(instances.size() >= 1, "At least one DriverService instance must be available");

        String token = getJWTToken();
        for (int i = 1; i <= 5; i++)
        {
            MvcResult result = mockMvc.perform(get("/users/drivers/me").header("Authorization", "Bearer " + token))
                    .andReturn();
            assertEquals(200, result.getResponse().getStatus(), "Request " + i + " failed: "
                    + result.getResponse().getContentAsString());
        }
        System.out.println("TC-5 PASSED : the system kept working with the remaining instance(s)");
    }
}
