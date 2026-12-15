package com.example.mymechanics.booking.repository;

import com.example.mymechanics.booking.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    Optional<Booking> findByCustomerIdAndClientRequestId(UUID customerId, UUID clientRequestId);

    Optional<Booking> findByIdAndCustomerId(UUID id, UUID customerId);

    Page<Booking> findAllByCustomerId(UUID customerId, Pageable pageable);

    Page<Booking> findAllByCustomerIdAndStatus(UUID customerId, BookingStatus status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id = :id and b.customerId = :customerId")
    Optional<Booking> findOwnedForUpdate(@Param("id") UUID id, @Param("customerId") UUID customerId);
}
