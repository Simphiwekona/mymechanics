package com.example.mymechanics.customer.service;

import com.example.mymechanics.customer.dto.response.CustomerDtos.*;
import com.example.mymechanics.customer.dto.response.CustomerOnboardingResponse;
import com.example.mymechanics.customer.entity.*;
import com.example.mymechanics.customer.enums.OnboardingStep;
import com.example.mymechanics.customer.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.Year;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerOnboardingService {
    private final CustomerProfileRepository profiles;
    private final CustomerAddressRepository addresses;
    private final VehicleRepository vehicles;
    private static final Set<String> PROVINCES = Set.of("Eastern Cape", "Free State", "Gauteng", "KwaZulu-Natal", "Limpopo", "Mpumalanga", "Northern Cape", "North West", "Western Cape");

    @Transactional(readOnly=true)
    public CustomerOnboardingResponse getStatus(String subject, boolean emailVerified) {
        return status(profiles.findByKeycloakUserId(subject).orElse(null), emailVerified);
    }

    private CustomerOnboardingResponse status(CustomerProfile p, boolean emailVerified) {
        boolean contact = p != null && p.getPhoneNumber() != null && !p.getPhoneNumber().isBlank();
        boolean address = p != null && addresses.findByCustomerIdAndDefaultAddressTrue(p.getId()).isPresent();
        boolean vehicle = p != null && vehicles.existsByCustomerId(p.getId());
        int progress = (emailVerified ? 25 : 0) + (contact ? 25 : 0) + (address ? 25 : 0) + (vehicle ? 25 : 0);
        boolean complete = progress == 100 && p != null && p.getOnboardingCompletedAt() != null;
        OnboardingStep next = !emailVerified ? OnboardingStep.VERIFY_EMAIL : !contact ? OnboardingStep.PERSONAL_DETAILS :
                !address ? OnboardingStep.ADDRESS : !vehicle ? OnboardingStep.VEHICLE : complete ? OnboardingStep.COMPLETED : OnboardingStep.REVIEW;
        return new CustomerOnboardingResponse(emailVerified, contact, address, vehicle, complete, progress, next);
    }

    // PostgreSQL upsert + row lock serialize concurrent writes for a single customer.
    // GET status is read-only; existing Keycloak users need no backfill to begin.
    private CustomerProfile lockProfile(String subject) {
        profiles.initialize(UUID.randomUUID(), subject);
        return profiles.findForUpdate(subject).orElseThrow();
    }
    private static void requireVerified(boolean verified) {
        if (!verified) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Email verification required");
    }
    private static String optional(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
    private static ContactResponse contact(CustomerProfile p) {
        return new ContactResponse(p.getPhoneNumber(), p.getAlternativePhone());
    }
    private static AddressResponse address(CustomerAddress a) {
        return new AddressResponse(a.getId(), a.getStreetAddress(), a.getAddressLine2(), a.getSuburb(), a.getCity(), a.getProvince(), a.getPostalCode(), a.isDefaultAddress());
    }
    private static VehicleResponse vehicle(Vehicle v) {
        return new VehicleResponse(v.getId(), v.getManufacturer(), v.getModel(), v.getManufacturingYear(), v.getRegistrationNumber(), v.getFuelType(), v.getTransmission(), v.getMileage(), v.getVin());
    }
    @Transactional(readOnly=true)
    public ContactResponse getContact(String subject) {
        return profiles.findByKeycloakUserId(subject).map(CustomerOnboardingService::contact)
                .orElse(new ContactResponse(null, null));
    }
    public ContactResponse saveContact(String subject, boolean verified, ContactRequest request) {
        requireVerified(verified);
        CustomerProfile p = lockProfile(subject);
        p.setPhoneNumber(request.phoneNumber());
        p.setAlternativePhone(optional(request.alternativePhone()));
        p.setUpdatedAt(Instant.now());
        return contact(p);
    }
    @Transactional(readOnly=true)
    public Optional<AddressResponse> getAddress(String subject) {
        return profiles.findByKeycloakUserId(subject)
                .flatMap(p -> addresses.findByCustomerIdAndDefaultAddressTrue(p.getId()))
                .map(CustomerOnboardingService::address);
    }
    public AddressResponse saveAddress(String subject, boolean verified, AddressRequest request) {
        requireVerified(verified);
        String province = PROVINCES.stream().filter(x -> x.equalsIgnoreCase(request.province().strip()))
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid South African province"));
        CustomerProfile p = lockProfile(subject);
        CustomerAddress a = addresses.findByCustomerIdAndDefaultAddressTrue(p.getId()).orElseGet(() -> {
            CustomerAddress created = new CustomerAddress();
            created.setId(UUID.randomUUID()); created.setCustomerId(p.getId()); created.setDefaultAddress(true);
            return created;
        });
        a.setStreetAddress(request.streetAddress().strip()); a.setAddressLine2(optional(request.addressLine2()));
        a.setSuburb(request.suburb().strip()); a.setCity(request.city().strip());
        a.setProvince(province); a.setPostalCode(request.postalCode());
        return address(addresses.save(a));
    }
    @Transactional(readOnly=true)
    public List<VehicleResponse> getVehicles(String subject) {
        return profiles.findByKeycloakUserId(subject)
                .map(p -> vehicles.findAllByCustomerId(p.getId()).stream().map(CustomerOnboardingService::vehicle).toList())
                .orElseGet(List::of);
    }
    public VehicleResponse addVehicle(String subject, boolean verified, VehicleRequest request) {
        requireVerified(verified);
        if (request.manufacturingYear() > Year.now().getValue() + 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid manufacturing year");
        String registration = request.registrationNumber().toUpperCase(Locale.ROOT).replaceAll("[ -]", "");
        if (!registration.matches("[A-Z0-9]{2,16}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid registration number");
        CustomerProfile p = lockProfile(subject);
        if (vehicles.existsByCustomerIdAndRegistrationNumber(p.getId(), registration))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle registration already exists for this customer");
        Vehicle v = new Vehicle(); v.setId(UUID.randomUUID()); v.setCustomerId(p.getId());
        v.setManufacturer(request.manufacturer().strip()); v.setModel(request.model().strip());
        v.setManufacturingYear(request.manufacturingYear()); v.setRegistrationNumber(registration);
        v.setFuelType(request.fuelType()); v.setTransmission(request.transmission()); v.setMileage(request.mileage());
        String vin = optional(request.vin()); v.setVin(vin == null ? null : vin.toUpperCase(Locale.ROOT));
        return vehicle(vehicles.save(v));
    }
    public CustomerOnboardingResponse complete(String subject, boolean verified) {
        requireVerified(verified);
        CustomerProfile p = lockProfile(subject);
        CustomerOnboardingResponse current = status(p, verified);
        if (current.completionPercentage() != 100)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Onboarding incomplete: " + current.nextStep());
        if (p.getOnboardingCompletedAt() == null) {
            p.setOnboardingCompletedAt(Instant.now()); p.setUpdatedAt(Instant.now());
        }
        return status(p, verified);
    }
    @Transactional(readOnly=true)
    public OverviewResponse getOverview(String subject, boolean verified) {
        if (!getStatus(subject, verified).onboardingCompleted())
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Complete customer onboarding first");
        return new OverviewResponse(getContact(subject), getAddress(subject).orElseThrow(), getVehicles(subject));
    }
}
