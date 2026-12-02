package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.RatingRequest;
import com.klef.ms.sdp.dto.RatingResponse;
import com.klef.ms.sdp.entity.Rating;
import com.klef.ms.sdp.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingServiceImpl implements RatingService {
    
    @Autowired
    private RatingRepository repository;

    private RatingResponse mapToResponse(Rating r) {
        if(r == null) return null;
        return RatingResponse.builder()
                .id(r.getId())
                .rideId(r.getRideId())
                .driverId(r.getDriverId())
                .userId(r.getUserId())
                .score(r.getScore())
                .feedback(r.getFeedback())
                .build();
    }

    @Override
    public RatingResponse submitRating(RatingRequest request) {
        Rating r = Rating.builder()
                .rideId(request.getRideId())
                .driverId(request.getDriverId())
                .userId(request.getUserId())
                .score(request.getScore())
                .feedback(request.getFeedback())
                .build();
        return mapToResponse(repository.save(r));
    }

    @Override
    public RatingResponse getRideRating(Long rideId) {
                Rating rating = repository.findByRideId(rideId);
        return mapToResponse(rating);
    }

    @Override
    public List<RatingResponse> getDriverRatings(Long driverId) {
        return repository.findByDriverId(driverId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public Double getDriverAverageRating(Long driverId) {
        List<Rating> ratings = repository.findByDriverId(driverId);
        if (ratings.isEmpty()) return 0.0;
        return ratings.stream().mapToInt(Rating::getScore).average().orElse(0.0);
    }
}
