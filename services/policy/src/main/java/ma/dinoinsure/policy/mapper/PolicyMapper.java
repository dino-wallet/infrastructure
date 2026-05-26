package ma.dinoinsure.policy.mapper;

import ma.dinoinsure.policy.dto.CreatePolicyDto;
import ma.dinoinsure.policy.dto.PolicyDto;
import ma.dinoinsure.policy.model.Policy;
import org.springframework.stereotype.Component;

@Component
public class PolicyMapper {

    public Policy toEntity(CreatePolicyDto dto) {
        return Policy.builder()
                .userId(dto.userId())
                .insurerName(dto.insurerName())
                .insurerLogoUrl(dto.insurerLogoUrl())
                .policyType(dto.policyType())
                .policyNumber(dto.policyNumber())
                .startDate(dto.startDate())
                .endDate(dto.endDate())
                .annualPremiumCentimes(dto.annualPremiumCentimes())
                .franchiseCentimes(dto.franchiseCentimes())
                .coverages(dto.coverages())
                .exclusions(dto.exclusions())
                .documentUrl(dto.documentUrl())
                .anonymizedSummary(dto.anonymizedSummary())
                .vehicleBrand(dto.vehicleBrand())
                .vehicleModel(dto.vehicleModel())
                .vehiclePlate(dto.vehiclePlate())
                .build();
    }

    public PolicyDto toDto(Policy entity) {
        return new PolicyDto(
                entity.getId(),
                entity.getUserId(),
                entity.getInsurerName(),
                entity.getInsurerLogoUrl(),
                entity.getPolicyType(),
                entity.getPolicyNumber(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getAnnualPremiumCentimes(),
                entity.getFranchiseCentimes(),
                entity.getCoverages(),
                entity.getExclusions(),
                entity.getDocumentUrl(),
                entity.getAnonymizedSummary(),
                entity.getVehicleBrand(),
                entity.getVehicleModel(),
                entity.getVehiclePlate(),
                entity.getCreatedAt()
        );
    }
}
