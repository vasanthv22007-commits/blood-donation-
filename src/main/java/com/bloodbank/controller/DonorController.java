package com.bloodbank.controller;

import com.bloodbank.model.Donor;
import com.bloodbank.repo.DonorRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/donors")
@RequiredArgsConstructor
public class DonorController {
    private final DonorRepository repo;

    /** Public view: phone is masked so donors are not exposed to scraping. */
    public record DonorView(Long id, String name, String bloodGroup, String city, String phone, LocalDate lastDonationDate) {
        static DonorView of(Donor d) {
            return new DonorView(d.getId(), d.getName(), d.getBloodGroup(), d.getCity(),
                "XXXXXX" + d.getPhone().substring(6), d.getLastDonationDate());
        }
    }

    @PostMapping
    public Donor register(@Valid @RequestBody Donor d) {
        d.setId(null);
        return repo.save(d);
    }

    @GetMapping("/search")
    public List<DonorView> search(@RequestParam(required = false) String bloodGroup,
                                  @RequestParam(required = false) String city) {
        String bg = (bloodGroup == null || bloodGroup.isBlank()) ? null : bloodGroup.trim();
        String c = (city == null || city.isBlank()) ? null : city.trim();
        return repo.search(bg, c, LocalDate.now().minusDays(90)).stream().map(DonorView::of).toList();
    }

    @PutMapping("/availability")
    public ResponseEntity<?> availability(@RequestParam String phone, @RequestParam boolean available) {
        return repo.findByPhone(phone)
            .map(x -> { x.setAvailable(available); repo.save(x); return ResponseEntity.ok(DonorView.of(x)); })
            .orElse(ResponseEntity.status(404).build());
    }
}
