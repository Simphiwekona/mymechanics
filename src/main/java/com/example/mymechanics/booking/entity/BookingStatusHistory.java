package com.example.mymechanics.booking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "booking_status_history")
@Getter
@Setter
@NoArgsConstructor
public class BookingStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "booking_id", nullable = false, updatable = false)
    private UUID bookingId;
    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 32)
    private BookingStatus previousStatus;
    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 32)
    private BookingStatus newStatus;
    @Column(name = "changed_by", nullable = false, length = 255)
    private String changedBy;
    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;
    @Column(length = 500)
    private String reason;
}
