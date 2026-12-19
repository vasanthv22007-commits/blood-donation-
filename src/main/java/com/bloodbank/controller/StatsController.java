package com.bloodbank.controller;

import com.bloodbank.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class StatsController {
    private final DonorRepository donors;
    private final BloodRequestRepository requests;
    private final DonationRepository donations;

    @GetMapping("/api/stats")
    public Map<String, Long> publicStats() {
        return Map.of("donors", donors.count(), "available", donors.countByAvailableTrue(),
            "activeRequests", requests.countByStatus("PENDING"), "donations", donations.count());
    }
}
