package com.bloodbank.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
public class Donor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String name;
    @Pattern(regexp = "A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-", message = "Invalid blood group")
    private String bloodGroup;
    @Column(unique = true)
    @Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits")
    private String phone;
    @NotBlank private String city;
    @Min(18) @Max(65) private int age;
    private boolean available = true;
    private LocalDate lastDonationDate;
    private LocalDateTime createdAt = LocalDateTime.now();
}
