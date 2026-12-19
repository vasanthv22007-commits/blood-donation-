package com.bloodbank.controller;

import com.bloodbank.model.BloodRequest;
import com.bloodbank.repo.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {
    private final BloodRequestRepository repo;
    private final DonorRepository donors;

    @PostMapping
    public Map<String, Object> create(@Valid @RequestBody BloodRequest r) {
        r.setId(null);
        r.setStatus("PENDING");
        BloodRequest saved = repo.save(r);
        int matched = donors.search(saved.getBloodGroup(), saved.getCity(), LocalDate.now().minusDays(90)).size();
        return Map.of("request", saved, "matchedDonors", matched);
    }

    @GetMapping("/active")
    public List<BloodRequest> active() {
        return repo.findByStatusOrderByCreatedAtDesc("PENDING");
    }
}
