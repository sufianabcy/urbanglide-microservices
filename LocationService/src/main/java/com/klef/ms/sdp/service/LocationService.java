package com.klef.ms.sdp.service;
import com.klef.ms.sdp.dto.LocationRequest;
import com.klef.ms.sdp.dto.LocationResponse;
import java.util.List;

public interface LocationService {
    LocationResponse addLocation(LocationRequest request);
    LocationResponse getLocationById(Long id);
    List<LocationResponse> getAllLocations();
}
