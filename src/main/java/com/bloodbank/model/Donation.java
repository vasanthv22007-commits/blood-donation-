package com.bloodbank.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class Donation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long donorId;
    private Long requestId;
    private LocalDate donatedOn = LocalDate.now();
}
