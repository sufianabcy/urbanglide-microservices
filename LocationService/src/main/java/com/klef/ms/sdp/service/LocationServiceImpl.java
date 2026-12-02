package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.LocationRequest;
import com.klef.ms.sdp.dto.LocationResponse;
import com.klef.ms.sdp.entity.Location;
import com.klef.ms.sdp.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LocationServiceImpl implements LocationService {
    
    @Autowired
    private LocationRepository repository;

    private LocationResponse mapToResponse(Location loc) {
        if(loc == null) return null;
        return LocationResponse.builder()
                .id(loc.getId())
                .latitude(loc.getLatitude())
                .longitude(loc.getLongitude())
                .address(loc.getAddress())
                .city(loc.getCity())
                .build();
    }

    @Override
    public LocationResponse addLocation(LocationRequest request) {
        Location loc = Location.builder()
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .address(request.getAddress())
                .city(request.getCity())
                .build();
        return mapToResponse(repository.save(loc));
    }

    @Override
    public LocationResponse getLocationById(Long id) {
        return mapToResponse(repository.findById(id).orElse(null));
    }

    @Override
    public List<LocationResponse> getAllLocations() {
        return repository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }
}
