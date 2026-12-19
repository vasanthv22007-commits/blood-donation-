package com.bloodbank.repo;

import com.bloodbank.model.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DonorRepository extends JpaRepository<Donor, Long> {
    /** Available + eligible donors (last donation on/before cutoff = today - 90 days). */
    @Query("select d from Donor d where d.available = true " +
           "and (:bg is null or d.bloodGroup = :bg) " +
           "and (:city is null or lower(d.city) = lower(:city)) " +
           "and (d.lastDonationDate is null or d.lastDonationDate <= :cutoff)")
    List<Donor> search(@Param("bg") String bg, @Param("city") String city, @Param("cutoff") LocalDate cutoff);

    Optional<Donor> findByPhone(String phone);
    long countByAvailableTrue();
}
