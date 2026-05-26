package ma.dinoinsure.policy.unit.service;

import ma.dinoinsure.policy.dto.*;
import ma.dinoinsure.policy.mapper.PolicyMapper;
import ma.dinoinsure.policy.model.Policy;
import ma.dinoinsure.policy.repository.PolicyRepository;
import ma.dinoinsure.policy.service.PolicyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository repository;
    @Mock
    private PolicyMapper mapper;
    @InjectMocks
    private PolicyService service;

    @Test
    void createPolicy_shouldReturnDto_whenValidInput() {
        var dto = new CreatePolicyDto("user-1", "Wafa", null, "AUTO", "WA-001",
                LocalDate.now(), LocalDate.now().plusYears(1),
                420000L, 200000L, List.of("RC"), List.of("DUI"),
                "http://doc.url", "summary", "Renault", "Clio", "123-A-456");
        var entity = Policy.builder().userId("user-1").build();
        var expected = new PolicyDto(UUID.randomUUID(), "user-1", "Wafa", null, "AUTO", "WA-001",
                LocalDate.now(), LocalDate.now().plusYears(1), 420000L, 200000L,
                List.of("RC"), List.of("DUI"), "http://doc.url", "summary",
                "Renault", "Clio", "123-A-456", null);

        when(mapper.toEntity(dto)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(expected);

        var result = service.createPolicy(dto);

        assertThat(result).isEqualTo(expected);
        verify(repository).save(entity);
    }

    @Test
    void getPolicy_shouldReturnDto_whenFound() {
        UUID policyId = UUID.randomUUID();
        var dto = new GetPolicyDto(policyId.toString(), "user-1");
        var entity = Policy.builder().id(policyId).userId("user-1").build();
        var expected = new PolicyDto(policyId, "user-1", "Wafa", null, "AUTO", null,
                null, null, null, null, List.of(), List.of(), null, null, null, null, null, null);

        when(repository.findByIdAndUserId(policyId, "user-1")).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(expected);

        var result = service.getPolicy(dto);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void getPolicy_shouldThrow_whenNotFound() {
        UUID policyId = UUID.randomUUID();
        when(repository.findByIdAndUserId(policyId, "user-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getPolicy(new GetPolicyDto(policyId.toString(), "user-1")))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Policy not found");
    }

    @Test
    void getUserPolicies_shouldReturnList() {
        var dto = new GetUserPoliciesDto("user-1");
        var entity = Policy.builder().userId("user-1").build();
        var policyDto = new PolicyDto(UUID.randomUUID(), "user-1", "Wafa", null, "AUTO", null,
                null, null, null, null, List.of(), List.of(), null, null, null, null, null, null);

        when(repository.findByUserId("user-1")).thenReturn(List.of(entity));
        when(mapper.toDto(entity)).thenReturn(policyDto);

        var result = service.getUserPolicies(dto);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(policyDto);
    }

    @Test
    void deletePolicy_shouldReturnTrue_whenFound() {
        UUID policyId = UUID.randomUUID();
        var entity = Policy.builder().id(policyId).userId("user-1").build();

        when(repository.findByIdAndUserId(policyId, "user-1")).thenReturn(Optional.of(entity));

        boolean result = service.deletePolicy(new DeletePolicyDto(policyId.toString(), "user-1"));

        assertThat(result).isTrue();
        verify(repository).delete(entity);
    }
}
