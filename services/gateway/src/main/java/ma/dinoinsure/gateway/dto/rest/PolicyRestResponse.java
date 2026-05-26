package ma.dinoinsure.gateway.dto.rest;

import java.util.List;

public record PolicyRestResponse(
        String id,
        String insurerName,
        String insurerLogoUrl,
        String policyType,
        String policyNumber,
        String startDate,
        String endDate,
        long annualPremiumCentimes,
        long franchiseCentimes,
        List<String> coverages,
        List<String> exclusions,
        String documentUrl,
        String vehicleBrand,
        String vehicleModel,
        int daysUntilExpiry,
        String expiryStatus
) {}
