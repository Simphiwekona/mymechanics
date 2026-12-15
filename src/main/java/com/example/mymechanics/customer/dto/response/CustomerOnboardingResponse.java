package com.example.mymechanics.customer.dto.response;

import com.example.mymechanics.customer.enums.OnboardingStep;

public record CustomerOnboardingResponse(
        boolean emailVerified,
        boolean personalDetailsCompleted,
        boolean addressCompleted,
        boolean vehicleCompleted,
        boolean onboardingCompleted,
        int completionPercentage,
        OnboardingStep nextStep
) {
}
