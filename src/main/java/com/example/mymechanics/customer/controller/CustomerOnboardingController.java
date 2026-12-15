package com.example.mymechanics.customer.controller;

import com.example.mymechanics.customer.dto.response.CustomerOnboardingResponse;
import com.example.mymechanics.customer.service.CustomerOnboardingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/me/onboarding")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerOnboardingController {

    private final CustomerOnboardingService customerOnboardingService;

    @GetMapping
    public ResponseEntity<CustomerOnboardingResponse> getStatus(
            @AuthenticationPrincipal Jwt jwt
            ){
        return ResponseEntity.ok(
                customerOnboardingService.getStatus(
                        jwt.getSubject(),
                        Boolean.TRUE.equals(
                                jwt.getClaimAsBoolean("email_verified")
                        )
                )
        );
    }

    @PostMapping("/complete")
    public ResponseEntity<CustomerOnboardingResponse> complete(
            @AuthenticationPrincipal Jwt jwt
    ){
        return ResponseEntity.ok(
                customerOnboardingService.complete(
                        jwt.getSubject(),
                        Boolean.TRUE.equals(
                                jwt.getClaimAsBoolean("email_verified")
                        )
                )
        );
    }
}
