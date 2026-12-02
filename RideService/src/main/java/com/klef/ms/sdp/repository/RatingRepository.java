package com.klef.ms.sdp.repository;

import com.klef.ms.sdp.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findByDriverId(Long driverId);
    Rating findByRideId(Long rideId);
}
