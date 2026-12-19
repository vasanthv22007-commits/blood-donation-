package com.bloodbank.controller;

import com.bloodbank.model.*;
import com.bloodbank.repo.*;
import com.bloodbank.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private static final Set<String> STATUSES = Set.of("PENDING", "FULFILLED", "CANCELLED");
    private final DonorRepository donors;
    private final BloodRequestRepository requests;
    private final DonationRepository donations;
    private final AdminRepository admins;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> b) {
        return admins.findByUsername(b.getOrDefault("username", ""))
            .filter(a -> encoder.matches(b.getOrDefault("password", ""), a.getPasswordHash()))
            .<ResponseEntity<?>>map(a -> ResponseEntity.ok(Map.of("token", jwt.generate(a.getUsername()))))
            .orElse(ResponseEntity.status(401).body(Map.of("error", "Invalid credentials")));
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        Map<String, Long> byGroup = donors.findAll().stream()
            .collect(Collectors.groupingBy(Donor::getBloodGroup, TreeMap::new, Collectors.counting()));
        return Map.of("totalDonors", donors.count(), "availableDonors", donors.countByAvailableTrue(),
            "pendingRequests", requests.countByStatus("PENDING"), "fulfilledRequests", requests.countByStatus("FULFILLED"),
            "donations", donations.count(), "donorsByGroup", byGroup);
    }

    @GetMapping("/donors")
    public List<Donor> allDonors() { return donors.findAll(); }

    @DeleteMapping("/donors/{id}")
    public void deleteDonor(@PathVariable Long id) { donors.deleteById(id); }

    @GetMapping("/requests")
    public List<BloodRequest> allRequests() { return requests.findAllByOrderByCreatedAtDesc(); }

    @PutMapping("/requests/{id}/status")
    public BloodRequest setStatus(@PathVariable Long id, @RequestParam String status) {
        if (!STATUSES.contains(status)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        BloodRequest r = requests.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        r.setStatus(status);
        return requests.save(r);
    }

    /** Auto-matching: available, eligible (90-day rule) donors with same group + city. */
    @GetMapping("/requests/{id}/matches")
    public List<Donor> matches(@PathVariable Long id) {
        BloodRequest r = requests.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return donors.search(r.getBloodGroup(), r.getCity(), LocalDate.now().minusDays(90));
    }

    @PostMapping("/requests/{id}/donations")
    public Map<String, String> recordDonation(@PathVariable Long id, @RequestParam Long donorId) {
        BloodRequest r = requests.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Donor d = donors.findById(donorId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Donation don = new Donation();
        don.setDonorId(donorId);
        don.setRequestId(id);
        donations.save(don);
        d.setLastDonationDate(LocalDate.now());
        d.setAvailable(false);
        donors.save(d);
        if (donations.countByRequestId(id) >= r.getUnits()) { r.setStatus("FULFILLED"); requests.save(r); }
        return Map.of("status", r.getStatus());
    }
}
