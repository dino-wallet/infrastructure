package ma.dinoinsure.policy.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PolicyDto(
        UUID id,
        String userId,
        String insurerName,
        String insurerLogoUrl,
        String policyType,
        String policyNumber,
        LocalDate startDate,
        LocalDate endDate,
        Long annualPremiumCentimes,
        Long franchiseCentimes,
        List<String> coverages,
        List<String> exclusions,
        String documentUrl,
        String anonymizedSummary,
        String vehicleBrand,
        String vehicleModel,
        String vehiclePlate,
        LocalDateTime createdAt
) {}
