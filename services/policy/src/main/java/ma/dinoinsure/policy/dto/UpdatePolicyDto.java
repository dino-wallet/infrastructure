package ma.dinoinsure.policy.dto;

import java.time.LocalDate;

public record UpdatePolicyDto(
        String policyId,
        String userId,
        String insurerName,
        LocalDate endDate,
        Long annualPremiumCentimes,
        Long franchiseCentimes
) {}
