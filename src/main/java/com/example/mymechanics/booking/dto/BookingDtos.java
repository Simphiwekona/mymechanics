package com.example.mymechanics.booking.dto;

import com.example.mymechanics.booking.entity.*;
import com.example.mymechanics.catalogue.entity.PricingModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.*;
import java.math.BigDecimal;

public final class BookingDtos {
    private BookingDtos() {
    }

    public record LocationRequest(
            @NotBlank @Size(max = 200) String streetAddress,
            @Size(max = 100) String addressLine2,
            @NotBlank @Size(max = 100) String suburb,
            @NotBlank @Size(max = 100) String city,
            @NotBlank @Size(max = 40) String province,
            @NotNull @Pattern(regexp = "[0-9]{4}") String postalCode,
            @DecimalMin("-90") @DecimalMax("90") @Digits(integer = 3, fraction = 6) BigDecimal latitude,
            @DecimalMin("-180") @DecimalMax("180") @Digits(integer = 3, fraction = 6) BigDecimal longitude
    ) {
    }

    public record CreateBookingRequest(
            @NotNull UUID clientRequestId, @NotNull UUID serviceId, @NotNull UUID vehicleId,
            @NotNull BookingType bookingType, @NotNull ServiceDeliveryMode deliveryMode,
            Instant scheduledAt, UUID addressId, @Valid LocationRequest customAddress,
            @NotBlank @Size(max = 2000) String description
    ) {
    }

    public record CancelBookingRequest(@Size(max = 500) String reason) {
    }

    public record LocationResponse(UUID sourceAddressId, String streetAddress, String addressLine2,
                                   String suburb, String city, String province, String postalCode, BigDecimal latitude,
                                   BigDecimal longitude) {
    }

    public record BookingResponse(UUID id, String reference, UUID serviceId, String serviceCode, String serviceName,
                                  PricingModel pricingModel, UUID vehicleId, String vehicleManufacturer,
                                  String vehicleModel, int vehicleYear,
                                  String vehicleRegistration, BookingType bookingType, ServiceDeliveryMode deliveryMode,
                                  BookingStatus status,
                                  Instant scheduledAt, String description, LocationResponse location, Instant createdAt,
                                  Instant updatedAt) {
    }

    public record TimelineEntry(BookingStatus previousStatus, BookingStatus newStatus, Instant changedAt,
                                String reason) {
    }

    public record BookingPage(List<BookingResponse> content, int page, int size, long totalElements, int totalPages) {
    }

    public record CreationResult(BookingResponse booking, boolean created) {
    }
}
