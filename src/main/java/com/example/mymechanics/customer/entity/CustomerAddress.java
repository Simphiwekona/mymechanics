package com.example.mymechanics.customer.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.util.UUID;
@Entity @Table(name="customer_addresses")
@Getter @Setter @NoArgsConstructor
public class CustomerAddress {
    @Id private UUID id;
    @Column(name="customer_id", nullable=false, updatable=false) private UUID customerId;
    @Column(name="street_address", nullable=false, length=200) private String streetAddress;
    @Column(name="address_line_2", length=100) private String addressLine2;
    @Column(nullable=false, length=100) private String suburb;
    @Column(nullable=false, length=100) private String city;
    @Column(nullable=false, length=40) private String province;
    @Column(name="postal_code", nullable=false, length=4) private String postalCode;
    @Column(name="is_default", nullable=false) private boolean defaultAddress;
}
