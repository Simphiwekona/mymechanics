package com.example.mymechanics.customer.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="customer_profiles")
@Getter @Setter @NoArgsConstructor
public class CustomerProfile {
    @Id private UUID id;
    @Column(name="keycloak_user_id", nullable=false, unique=true, updatable=false, length=255)
    private String keycloakUserId;
    @Column(name="phone_number", length=16) private String phoneNumber;
    @Column(name="alternative_phone", length=16) private String alternativePhone;
    @Column(name="onboarding_completed_at") private Instant onboardingCompletedAt;
    @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;
}
