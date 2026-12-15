package com.example.mymechanics.customer.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.util.UUID;
@Entity @Table(name="vehicles")
@Getter @Setter @NoArgsConstructor
public class Vehicle {
    @Id private UUID id;
    @Column(name="customer_id", nullable=false, updatable=false) private UUID customerId;
    @Column(nullable=false, length=80) private String manufacturer;
    @Column(nullable=false, length=80) private String model;
    @Column(name="manufacturing_year", nullable=false) private int manufacturingYear;
    @Column(name="registration_number", nullable=false, length=16) private String registrationNumber;
    @Enumerated(EnumType.STRING) @Column(name="fuel_type", nullable=false, length=20) private FuelType fuelType;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Transmission transmission;
    private Integer mileage;
    @Column(length=17) private String vin;
    public enum FuelType { PETROL, DIESEL, HYBRID, ELECTRIC, OTHER }
    public enum Transmission { MANUAL, AUTOMATIC, OTHER }
}
