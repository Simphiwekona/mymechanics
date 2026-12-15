package com.example.mymechanics.booking.service;

import com.example.mymechanics.booking.dto.BookingDtos.*;
import com.example.mymechanics.booking.entity.*;
import com.example.mymechanics.booking.repository.*;
import com.example.mymechanics.customer.entity.*;
import com.example.mymechanics.customer.repository.*;
import com.example.mymechanics.catalogue.repository.ServiceItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookings;
    private final BookingStatusHistoryRepository history;
    private final CustomerProfileRepository customers;
    private final CustomerAddressRepository addresses;
    private final VehicleRepository vehicles;
    private final ServiceItemRepository services;

    @Transactional
    public CreationResult create(String subject, CreateBookingRequest request) {
        // Serialize creates for this customer, using the existing onboarding repository lock.
        var customer = customers.findForUpdate(subject).orElseThrow(() -> forbidden("Customer profile required"));
        if (customer.getOnboardingCompletedAt() == null) throw forbidden("Complete onboarding first");
        String hash = fingerprint(request);
        var existing = bookings.findByCustomerIdAndClientRequestId(customer.getId(), request.clientRequestId());
        if (existing.isPresent()) {
            if (!existing.get().getRequestHash().equals(hash))
                throw conflict("clientRequestId was already used for a different request");
            return new CreationResult(response(existing.get()), false);
        }
        Instant now = Instant.now();
        if (request.deliveryMode() != ServiceDeliveryMode.MOBILE) throw bad("Workshop bookings are not available yet");
        if (request.bookingType() == BookingType.SCHEDULED && (request.scheduledAt() == null || !request.scheduledAt().isAfter(now)))
            throw bad("Scheduled time must be in the future");
        if (request.bookingType() == BookingType.ASAP && request.scheduledAt() != null)
            throw bad("ASAP booking must not specify scheduledAt");
        if ((request.addressId() == null) == (request.customAddress() == null))
            throw bad("Provide exactly one addressId or customAddress");
        var vehicle = vehicles.findById(request.vehicleId()).filter(v -> v.getCustomerId().equals(customer.getId())).orElseThrow(() -> missing("Vehicle not found"));
        var service = services.findAvailableById(request.serviceId()).orElseThrow(() -> missing("Service not available"));
        if (request.bookingType() == BookingType.ASAP && !service.isSupportsAsap())
            throw bad("Service does not support ASAP");
        if (request.bookingType() == BookingType.SCHEDULED && !service.isSupportsScheduled())
            throw bad("Service does not support scheduled bookings");
        Booking b = new Booking();
        b.setReference("MM-" + UUID.randomUUID());
        b.setCustomerId(customer.getId());
        b.setClientRequestId(request.clientRequestId());
        b.setRequestHash(hash);
        b.setVehicleId(vehicle.getId());
        b.setVehicleManufacturer(vehicle.getManufacturer());
        b.setVehicleModel(vehicle.getModel());
        b.setVehicleYear(vehicle.getManufacturingYear());
        b.setVehicleRegistration(vehicle.getRegistrationNumber());
        b.setServiceId(service.getId());
        b.setServiceCode(service.getCode());
        b.setServiceName(service.getName());
        b.setPricingModel(service.getPricingModel());
        b.setBookingType(request.bookingType());
        b.setDeliveryMode(request.deliveryMode());
        b.setScheduledAt(request.scheduledAt());
        b.setDescription(request.description().strip());
        b.setStatus(BookingStatus.REQUESTED);
        b.setCreatedAt(now);
        b.setUpdatedAt(now);
        if (request.addressId() != null) {
            var a = addresses.findById(request.addressId()).filter(x -> x.getCustomerId().equals(customer.getId())).orElseThrow(() -> missing("Address not found"));
            b.setSourceAddressId(a.getId());
            b.setStreetAddress(a.getStreetAddress());
            b.setAddressLine2(a.getAddressLine2());
            b.setSuburb(a.getSuburb());
            b.setCity(a.getCity());
            b.setProvince(a.getProvince());
            b.setPostalCode(a.getPostalCode());
        } else {
            var a = request.customAddress();
            if ((a.latitude() == null) != (a.longitude() == null))
                throw bad("Latitude and longitude must be supplied together");
            b.setStreetAddress(a.streetAddress().strip());
            b.setAddressLine2(clean(a.addressLine2()));
            b.setSuburb(a.suburb().strip());
            b.setCity(a.city().strip());
            b.setProvince(a.province().strip());
            b.setPostalCode(a.postalCode());
            b.setLatitude(a.latitude());
            b.setLongitude(a.longitude());
        }
        b = bookings.save(b);
        event(b, null, BookingStatus.REQUESTED, subject, null, now);
        return new CreationResult(response(b), true);
    }

    @Transactional(readOnly = true)
    public BookingPage list(String subject, int page, int size, BookingStatus status) {
        if (page < 0 || size < 1 || size > 100) throw bad("page must be >= 0 and size between 1 and 100");
        UUID customer = customerId(subject);
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        var result = status == null ? bookings.findAllByCustomerId(customer, pageable) : bookings.findAllByCustomerIdAndStatus(customer, status, pageable);
        return new BookingPage(result.getContent().stream().map(BookingService::response).toList(), page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public BookingResponse get(String subject, UUID id) {
        return response(owned(subject, id));
    }

    @Transactional(readOnly = true)
    public List<TimelineEntry> timeline(String subject, UUID id) {
        owned(subject, id);
        return history.findAllByBookingIdOrderByChangedAtAscIdAsc(id).stream().map(h -> new TimelineEntry(h.getPreviousStatus(), h.getNewStatus(), h.getChangedAt(), h.getReason())).toList();
    }

    @Transactional
    public BookingResponse cancel(String subject, UUID id, CancelBookingRequest request) {
        var b = bookings.findOwnedForUpdate(id, customerId(subject)).orElseThrow(() -> missing("Booking not found"));
        if (b.getStatus() == BookingStatus.CANCELLED) return response(b);
        if (b.getStatus() != BookingStatus.REQUESTED)
            throw conflict("Booking cannot be cancelled in its current state");
        var now = Instant.now();
        var old = b.getStatus();
        b.setStatus(BookingStatus.CANCELLED);
        b.setUpdatedAt(now);
        event(b, old, BookingStatus.CANCELLED, subject, request == null ? null : clean(request.reason()), now);
        return response(b);
    }

    private UUID customerId(String subject) {
        return customers.findByKeycloakUserId(subject).orElseThrow(() -> forbidden("Customer profile required")).getId();
    }

    private Booking owned(String subject, UUID id) {
        return bookings.findByIdAndCustomerId(id, customerId(subject)).orElseThrow(() -> missing("Booking not found"));
    }

    private void event(Booking b, BookingStatus previous, BookingStatus next, String subject, String reason, Instant now) {
        var h = new BookingStatusHistory();
        h.setBookingId(b.getId());
        h.setPreviousStatus(previous);
        h.setNewStatus(next);
        h.setChangedBy(subject);
        h.setChangedAt(now);
        h.setReason(reason);
        history.save(h);
    }

    private static BookingResponse response(Booking b) {
        var location = new LocationResponse(b.getSourceAddressId(), b.getStreetAddress(), b.getAddressLine2(), b.getSuburb(), b.getCity(), b.getProvince(), b.getPostalCode(), b.getLatitude(), b.getLongitude());
        return new BookingResponse(b.getId(), b.getReference(), b.getServiceId(), b.getServiceCode(), b.getServiceName(), b.getPricingModel(), b.getVehicleId(), b.getVehicleManufacturer(), b.getVehicleModel(), b.getVehicleYear(), b.getVehicleRegistration(), b.getBookingType(), b.getDeliveryMode(), b.getStatus(), b.getScheduledAt(), b.getDescription(), location, b.getCreatedAt(), b.getUpdatedAt());
    }

    private static String clean(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }

    private static String decimal(BigDecimal n) {
        return n == null ? null : n.stripTrailingZeros().toPlainString();
    }

    private static String fingerprint(CreateBookingRequest r) {
        var a = r.customAddress();
        var buf = new StringBuilder();
        Object[] values = {r.serviceId(), r.vehicleId(), r.bookingType(), r.deliveryMode(), r.scheduledAt(), r.addressId(), clean(r.description()), a == null ? null : clean(a.streetAddress()), a == null ? null : clean(a.addressLine2()), a == null ? null : clean(a.suburb()), a == null ? null : clean(a.city()), a == null ? null : clean(a.province()), a == null ? null : a.postalCode(), a == null ? null : decimal(a.latitude()), a == null ? null : decimal(a.longitude())};
        for (Object v : values) {
            if (v == null) buf.append("-1:");
            else {
                String s = v.toString();
                buf.append(s.length()).append(':').append(s);
            }
        }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(buf.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static ResponseStatusException bad(String m) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, m);
    }

    private static ResponseStatusException missing(String m) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, m);
    }

    private static ResponseStatusException forbidden(String m) {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, m);
    }

    private static ResponseStatusException conflict(String m) {
        return new ResponseStatusException(HttpStatus.CONFLICT, m);
    }
}
