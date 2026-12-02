package com.klef.ms.sdp.repository;

import com.klef.ms.sdp.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByRideId(Long rideId);
    List<Payment> findByUserId(Long userId);
    boolean existsByRideIdAndStatus(Long rideId, String status);
}
