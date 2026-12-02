package com.klef.ms.sdp.service;
import com.klef.ms.sdp.dto.RatingRequest;
import com.klef.ms.sdp.dto.RatingResponse;
import java.util.List;

public interface RatingService {
    RatingResponse submitRating(RatingRequest request);
    RatingResponse getRideRating(Long rideId);
    List<RatingResponse> getDriverRatings(Long driverId);
    Double getDriverAverageRating(Long driverId);
}
