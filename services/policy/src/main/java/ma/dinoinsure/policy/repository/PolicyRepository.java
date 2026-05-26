package ma.dinoinsure.policy.repository;

import ma.dinoinsure.policy.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PolicyRepository extends JpaRepository<Policy, UUID> {
    Optional<Policy> findByIdAndUserId(UUID id, String userId);
    List<Policy> findByUserId(String userId);
}
