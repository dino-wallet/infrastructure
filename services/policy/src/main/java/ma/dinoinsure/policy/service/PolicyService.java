package ma.dinoinsure.policy.service;

import lombok.RequiredArgsConstructor;
import ma.dinoinsure.policy.dto.*;
import ma.dinoinsure.policy.mapper.PolicyMapper;
import ma.dinoinsure.policy.model.Policy;
import ma.dinoinsure.policy.repository.PolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyRepository repository;
    private final PolicyMapper mapper;

    public PolicyDto createPolicy(CreatePolicyDto dto) {
        Policy entity = mapper.toEntity(dto);
        return mapper.toDto(repository.save(entity));
    }

    public PolicyDto updatePolicy(UpdatePolicyDto dto) {
        Policy policy = repository.findByIdAndUserId(UUID.fromString(dto.policyId()), dto.userId())
                .orElseThrow(() -> new RuntimeException("Policy not found: " + dto.policyId()));

        if (dto.insurerName() != null && !dto.insurerName().isBlank()) {
            policy.setInsurerName(dto.insurerName());
        }
        if (dto.endDate() != null) {
            policy.setEndDate(dto.endDate());
        }
        if (dto.annualPremiumCentimes() != null) {
            policy.setAnnualPremiumCentimes(dto.annualPremiumCentimes());
        }
        if (dto.franchiseCentimes() != null) {
            policy.setFranchiseCentimes(dto.franchiseCentimes());
        }
        return mapper.toDto(repository.save(policy));
    }

    @Transactional(readOnly = true)
    public PolicyDto getPolicy(GetPolicyDto dto) {
        return repository.findByIdAndUserId(UUID.fromString(dto.policyId()), dto.userId())
                .map(mapper::toDto)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + dto.policyId()));
    }

    @Transactional(readOnly = true)
    public List<PolicyDto> getUserPolicies(GetUserPoliciesDto dto) {
        return repository.findByUserId(dto.userId())
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    public boolean deletePolicy(DeletePolicyDto dto) {
        Policy policy = repository.findByIdAndUserId(UUID.fromString(dto.policyId()), dto.userId())
                .orElseThrow(() -> new RuntimeException("Policy not found: " + dto.policyId()));
        repository.delete(policy);
        return true;
    }
}
