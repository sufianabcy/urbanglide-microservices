package com.klef.ms.sdp.repository;

import com.klef.ms.sdp.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByEmail(String email);
    Optional<Driver> findByUserId(Long userId);

    // Returns 0 when the driver isn't in the expected status any more
    @Modifying(clearAutomatically = true)
    @Query("update Driver d set d.status = :next where d.id = :id and d.status = :expected")
    int updateStatusIfCurrent(@Param("id") Long id, @Param("expected") String expected, @Param("next") String next);
    List<Driver> findByStatus(String status);
}
