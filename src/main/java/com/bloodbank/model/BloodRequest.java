package com.bloodbank.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class BloodRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String patientName;
    @Pattern(regexp = "A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-", message = "Invalid blood group")
    private String bloodGroup;
    @Min(1) private int units;
    @NotBlank private String hospital;
    @NotBlank private String city;
    @Pattern(regexp = "\\d{10}", message = "Contact must be 10 digits")
    private String contact;
    private String status = "PENDING"; // PENDING | FULFILLED | CANCELLED
    private LocalDateTime createdAt = LocalDateTime.now();
}
