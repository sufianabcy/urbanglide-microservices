package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Body sent to DriverService POST /drivers/add
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverRequest {
    private Long userId;
    private String email;
    private String name;
    private String phone;
    private String licenseNumber;
    private String vehicleDetails;
}
