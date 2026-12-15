package com.example.mymechanics.booking.repository;

import com.example.mymechanics.booking.entity.BookingStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface BookingStatusHistoryRepository extends JpaRepository<BookingStatusHistory, UUID> {
    List<BookingStatusHistory> findAllByBookingIdOrderByChangedAtAscIdAsc(UUID bookingId);
}
