package com.klef.ms.sdp.repository;

import com.klef.ms.sdp.entity.Ride;
import com.klef.ms.sdp.entity.RideStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {
    List<Ride> findByUserId(Long userId);
    List<Ride> findByDriverId(Long driverId);
    List<Ride> findByStatus(RideStatus status);

    // One statement that only matches a ride still REQUESTED, so two drivers can't both accept it.
    // Returns 0 when someone else got there first.
    @Modifying(clearAutomatically = true)
    @Query("update Ride r set r.status = :accepted, r.driverId = :driverId, r.acceptedAt = :acceptedAt "
            + "where r.id = :id and r.status = :requested")
    int acceptIfRequested(@Param("id") Long id,
                          @Param("driverId") Long driverId,
                          @Param("acceptedAt") LocalDateTime acceptedAt,
                          @Param("requested") RideStatus requested,
                          @Param("accepted") RideStatus accepted);
}
