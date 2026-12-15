package com.example.mymechanics.customer.dto.response;
import jakarta.validation.constraints.*;
import com.example.mymechanics.customer.entity.Vehicle.FuelType;
import com.example.mymechanics.customer.entity.Vehicle.Transmission;
import java.util.List;
import java.util.UUID;
public final class CustomerDtos {
    private CustomerDtos() {}
    public record ContactRequest(
        @NotBlank @Pattern(regexp="^\\+[1-9][0-9]{7,14}$") String phoneNumber,
        @Pattern(regexp="^$|^\\+[1-9][0-9]{7,14}$") String alternativePhone) {}
    public record ContactResponse(String phoneNumber, String alternativePhone) {}
    public record AddressRequest(
        @NotBlank @Size(max=200) String streetAddress,
        @Size(max=100) String addressLine2,
        @NotBlank @Size(max=100) String suburb,
        @NotBlank @Size(max=100) String city,
        @NotBlank @Size(max=40) String province,
        @NotBlank @Pattern(regexp="[0-9]{4}") String postalCode) {}
    public record AddressResponse(UUID id, String streetAddress, String addressLine2,
        String suburb, String city, String province, String postalCode, boolean defaultAddress) {}
    public record VehicleRequest(
        @NotBlank @Size(max=80) String manufacturer,
        @NotBlank @Size(max=80) String model,
        @NotNull @Min(1900) Integer manufacturingYear,
        @NotBlank @Pattern(regexp="[A-Za-z0-9 -]{2,20}") String registrationNumber,
        @NotNull FuelType fuelType, @NotNull Transmission transmission,
        @PositiveOrZero Integer mileage,
        @Pattern(regexp="(?i)^$|^[A-HJ-NPR-Z0-9]{17}$") String vin) {}
    public record VehicleResponse(UUID id, String manufacturer, String model, int manufacturingYear,
        String registrationNumber, FuelType fuelType, Transmission transmission, Integer mileage, String vin) {}
    public record OverviewResponse(ContactResponse contact, AddressResponse address, List<VehicleResponse> vehicles) {}
}
