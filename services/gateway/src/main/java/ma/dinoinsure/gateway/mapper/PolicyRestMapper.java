package ma.dinoinsure.gateway.mapper;

import ma.dinoinsure.gateway.dto.rest.PolicyRestResponse;
import ma.dinoinsure.policy.v1.PolicyResponseGrpc;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Component
public class PolicyRestMapper {

    public PolicyRestResponse toRestResponse(PolicyResponseGrpc grpc) {
        LocalDate endDate = unixToLocalDate(grpc.getEndDateUnix());
        int daysUntilExpiry = endDate != null
                ? (int) ChronoUnit.DAYS.between(LocalDate.now(), endDate)
                : 0;
        String expiryStatus = computeExpiryStatus(daysUntilExpiry);

        return new PolicyRestResponse(
                grpc.getId(),
                grpc.getInsurerName(),
                grpc.getInsurerLogoUrl().isBlank() ? null : grpc.getInsurerLogoUrl(),
                grpc.getPolicyType().name().replace("POLICY_TYPE_", ""),
                grpc.getPolicyNumber().isBlank() ? null : grpc.getPolicyNumber(),
                formatDate(grpc.getStartDateUnix()),
                formatDate(grpc.getEndDateUnix()),
                grpc.getAnnualPremium().getAmountCentimes(),
                grpc.getFranchise().getAmountCentimes(),
                grpc.getCoveragesList(),
                grpc.getExclusionsList(),
                grpc.getDocumentUrl().isBlank() ? null : grpc.getDocumentUrl(),
                grpc.getVehicleBrand().isBlank() ? null : grpc.getVehicleBrand(),
                grpc.getVehicleModel().isBlank() ? null : grpc.getVehicleModel(),
                daysUntilExpiry,
                expiryStatus
        );
    }

    private String computeExpiryStatus(int daysUntilExpiry) {
        if (daysUntilExpiry < 0) return "EXPIRED";
        if (daysUntilExpiry <= 30) return "CRITICAL";
        if (daysUntilExpiry <= 60) return "WARNING";
        return "OK";
    }

    private LocalDate unixToLocalDate(long unix) {
        if (unix == 0) return null;
        return Instant.ofEpochSecond(unix).atZone(ZoneOffset.UTC).toLocalDate();
    }

    private String formatDate(long unix) {
        if (unix == 0) return null;
        return unixToLocalDate(unix).format(DateTimeFormatter.ISO_LOCAL_DATE);
    }
}
