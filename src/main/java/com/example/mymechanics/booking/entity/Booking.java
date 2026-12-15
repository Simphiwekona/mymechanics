package com.example.mymechanics.booking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;
import java.math.BigDecimal;

import com.example.mymechanics.catalogue.entity.PricingModel;

@Entity
@Table(name = "service_bookings", uniqueConstraints = @UniqueConstraint(name = "uq_booking_request", columnNames = {"customer_id", "client_request_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, unique = true, length = 40, updatable = false)
    private String reference;
    @Column(name = "customer_id", nullable = false, updatable = false)
    private UUID customerId;
    @Column(name = "client_request_id", nullable = false, updatable = false)
    private UUID clientRequestId;
    @Column(name = "request_hash", nullable = false, length = 64, updatable = false)
    private String requestHash;
    @Column(name = "vehicle_id", nullable = false, updatable = false)
    private UUID vehicleId;
    @Column(name = "service_id", nullable = false, updatable = false)
    private UUID serviceId;
    @Column(name = "service_code", nullable = false, length = 64)
    private String serviceCode;
    @Column(name = "service_name", nullable = false, length = 120)
    private String serviceName;
    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_model", nullable = false, length = 32)
    private PricingModel pricingModel;
    @Column(name = "vehicle_manufacturer", nullable = false, length = 80)
    private String vehicleManufacturer;
    @Column(name = "vehicle_model", nullable = false, length = 80)
    private String vehicleModel;
    @Column(name = "vehicle_year", nullable = false)
    private int vehicleYear;
    @Column(name = "vehicle_registration", nullable = false, length = 16)
    private String vehicleRegistration;
    @Enumerated(EnumType.STRING)
    @Column(name = "booking_type", nullable = false, length = 16)
    private BookingType bookingType;
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_mode", nullable = false, length = 16)
    private ServiceDeliveryMode deliveryMode;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BookingStatus status;
    @Column(name = "scheduled_at")
    private Instant scheduledAt;
    @Column(nullable = false, length = 2000)
    private String description;
    @Column(name = "source_address_id")
    private UUID sourceAddressId;
    @Column(name = "street_address", nullable = false, length = 200)
    private String streetAddress;
    @Column(name = "address_line_2", length = 100)
    private String addressLine2;
    @Column(nullable = false, length = 100)
    private String suburb;
    @Column(nullable = false, length = 100)
    private String city;
    @Column(nullable = false, length = 40)
    private String province;
    @Column(name = "postal_code", nullable = false, length = 4)
    private String postalCode;
    @Column(precision = 9, scale = 6)
    private BigDecimal latitude;
    @Column(precision = 9, scale = 6)
    private BigDecimal longitude;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version
    @Column(nullable = false)
    private long version;
}
