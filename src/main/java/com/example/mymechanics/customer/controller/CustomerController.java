package com.example.mymechanics.customer.controller;
import com.example.mymechanics.customer.dto.response.CustomerDtos.*;
import com.example.mymechanics.customer.service.CustomerOnboardingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/customers")
@RequiredArgsConstructor @PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {
    private final CustomerOnboardingService onboarding;
    private static boolean verified(Jwt jwt) { return Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified")); }
    @GetMapping("/me/profile")
    public ContactResponse getContact(@AuthenticationPrincipal Jwt jwt) { return onboarding.getContact(jwt.getSubject()); }
    @PutMapping("/me/profile")
    public ContactResponse saveContact(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ContactRequest body) {
        return onboarding.saveContact(jwt.getSubject(), verified(jwt), body);
    }
    @GetMapping("/me/address")
    public ResponseEntity<AddressResponse> getAddress(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.of(onboarding.getAddress(jwt.getSubject()));
    }
    @PutMapping("/me/address")
    public AddressResponse saveAddress(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddressRequest body) {
        return onboarding.saveAddress(jwt.getSubject(), verified(jwt), body);
    }
    @PostMapping("/me/vehicles") @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse addVehicle(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody VehicleRequest body) {
        return onboarding.addVehicle(jwt.getSubject(), verified(jwt), body);
    }
    @GetMapping("/me/vehicles")
    public List<VehicleResponse> getVehicles(@AuthenticationPrincipal Jwt jwt) { return onboarding.getVehicles(jwt.getSubject()); }
    @GetMapping("/overview")
    @PreAuthorize("hasRole('CUSTOMER') and @customerAccessService.hasCompletedOnboarding(authentication)")
    public OverviewResponse getOverview(@AuthenticationPrincipal Jwt jwt) {
        return onboarding.getOverview(jwt.getSubject(), verified(jwt));
    }
}
