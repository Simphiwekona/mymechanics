package com.example.mymechanics.booking.controller;

import com.example.mymechanics.booking.dto.BookingDtos.*;
import com.example.mymechanics.booking.entity.BookingStatus;
import com.example.mymechanics.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;

@RestController
@RequestMapping("/api/customers/me/bookings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER') and @customerAccessService.hasCompletedOnboarding(authentication)")
public class BookingController {
    private final BookingService service;

    @PostMapping
    public ResponseEntity<BookingResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateBookingRequest request) {
        var result = service.create(jwt.getSubject(), request);
        return result.created() ? ResponseEntity.created(URI.create("/api/customers/me/bookings/" + result.booking().id())).body(result.booking()) : ResponseEntity.ok(result.booking());
    }

    @GetMapping
    public BookingPage list(@AuthenticationPrincipal Jwt jwt, @RequestParam(name = "page", defaultValue = "0") int page, @RequestParam(name = "size", defaultValue = "20") int size, @RequestParam(name = "status", required = false) BookingStatus status) {
        return service.list(jwt.getSubject(), page, size, status);
    }

    @GetMapping("/{id}")
    public BookingResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id) {
        return service.get(jwt.getSubject(), id);
    }

    @GetMapping("/{id}/timeline")
    public List<TimelineEntry> timeline(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id) {
        return service.timeline(jwt.getSubject(), id);
    }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") UUID id, @Valid @RequestBody(required = false) CancelBookingRequest request) {
        return service.cancel(jwt.getSubject(), id, request);
    }
}
