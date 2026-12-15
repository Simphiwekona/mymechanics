package com.example.mymechanics.customer.service;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
@Service("customerAccessService") @RequiredArgsConstructor
public class CustomerAccessService {
    private final CustomerOnboardingService onboarding;
    public boolean hasCompletedOnboarding(Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken token) || !token.isAuthenticated()) return false;
        if (token.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"))) return false;
        var jwt = token.getToken();
        return onboarding.getStatus(jwt.getSubject(), Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))).onboardingCompleted();
    }
}
