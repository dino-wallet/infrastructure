package ma.dinoinsure.policy.mapper;

import ma.dinoinsure.common.v1.Money;
import ma.dinoinsure.common.v1.PolicyType;
import ma.dinoinsure.policy.dto.*;
import ma.dinoinsure.policy.v1.*;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Component
public class PolicyGrpcMapper {

    public CreatePolicyDto toCreateDto(CreatePolicyRequestGrpc request) {
        return new CreatePolicyDto(
                request.getUserId(),
                request.getInsurerName(),
                request.getInsurerLogoUrl(),
                request.getPolicyType().name(),
                request.getPolicyNumber(),
                unixToLocalDate(request.getStartDateUnix()),
                unixToLocalDate(request.getEndDateUnix()),
                request.getAnnualPremium().getAmountCentimes(),
                request.getFranchise().getAmountCentimes(),
                request.getCoveragesList(),
                request.getExclusionsList(),
                request.getDocumentUrl(),
                request.getAnonymizedSummary(),
                request.getVehicleBrand(),
                request.getVehicleModel(),
                request.getVehiclePlate()
        );
    }

    public UpdatePolicyDto toUpdateDto(UpdatePolicyRequestGrpc request) {
        return new UpdatePolicyDto(
                request.getPolicyId(),
                request.getUserId(),
                request.getInsurerName(),
                unixToLocalDate(request.getEndDateUnix()),
                request.getAnnualPremium().getAmountCentimes(),
                request.getFranchise().getAmountCentimes()
        );
    }

    public GetPolicyDto toGetDto(GetPolicyRequestGrpc request) {
        return new GetPolicyDto(request.getPolicyId(), request.getUserId());
    }

    public GetUserPoliciesDto toGetUserPoliciesDto(GetUserPoliciesRequestGrpc request) {
        return new GetUserPoliciesDto(request.getUserId());
    }

    public DeletePolicyDto toDeleteDto(DeletePolicyRequestGrpc request) {
        return new DeletePolicyDto(request.getPolicyId(), request.getUserId());
    }

    public PolicyResponseGrpc toProto(PolicyDto dto) {
        PolicyResponseGrpc.Builder builder = PolicyResponseGrpc.newBuilder()
                .setId(dto.id().toString())
                .setUserId(dto.userId())
                .setInsurerName(dto.insurerName())
                .setPolicyType(PolicyType.valueOf(dto.policyType()))
                .setAnnualPremium(Money.newBuilder()
                        .setAmountCentimes(dto.annualPremiumCentimes() != null ? dto.annualPremiumCentimes() : 0)
                        .setCurrency("MAD")
                        .build())
                .setFranchise(Money.newBuilder()
                        .setAmountCentimes(dto.franchiseCentimes() != null ? dto.franchiseCentimes() : 0)
                        .setCurrency("MAD")
                        .build())
                .setCreatedAtUnix(dto.createdAt() != null ?
                        dto.createdAt().toEpochSecond(ZoneOffset.UTC) : 0);

        if (dto.insurerLogoUrl() != null) builder.setInsurerLogoUrl(dto.insurerLogoUrl());
        if (dto.policyNumber() != null) builder.setPolicyNumber(dto.policyNumber());
        if (dto.startDate() != null) builder.setStartDateUnix(localDateToUnix(dto.startDate()));
        if (dto.endDate() != null) builder.setEndDateUnix(localDateToUnix(dto.endDate()));
        if (dto.coverages() != null) builder.addAllCoverages(dto.coverages());
        if (dto.exclusions() != null) builder.addAllExclusions(dto.exclusions());
        if (dto.documentUrl() != null) builder.setDocumentUrl(dto.documentUrl());
        if (dto.anonymizedSummary() != null) builder.setAnonymizedSummary(dto.anonymizedSummary());
        if (dto.vehicleBrand() != null) builder.setVehicleBrand(dto.vehicleBrand());
        if (dto.vehicleModel() != null) builder.setVehicleModel(dto.vehicleModel());
        if (dto.vehiclePlate() != null) builder.setVehiclePlate(dto.vehiclePlate());

        return builder.build();
    }

    private LocalDate unixToLocalDate(long unix) {
        if (unix == 0) return null;
        return Instant.ofEpochSecond(unix).atZone(ZoneOffset.UTC).toLocalDate();
    }

    private long localDateToUnix(LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toEpochSecond();
    }
}
