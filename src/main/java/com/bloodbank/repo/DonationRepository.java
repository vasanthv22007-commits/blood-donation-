package com.bloodbank.repo;

import com.bloodbank.model.Donation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    long countByRequestId(Long requestId);
}
