package com.bloodbank.repo;

import com.bloodbank.model.BloodRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {
    List<BloodRequest> findByStatusOrderByCreatedAtDesc(String status);
    List<BloodRequest> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);
}
