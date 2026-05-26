package ma.dinoinsure.policy.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "policies")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "insurer_name", nullable = false)
    private String insurerName;

    @Column(name = "insurer_logo_url")
    private String insurerLogoUrl;

    @Column(name = "policy_type", nullable = false)
    private String policyType;

    @Column(name = "policy_number")
    private String policyNumber;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "annual_premium_centimes")
    private Long annualPremiumCentimes;

    @Column(name = "franchise_centimes")
    private Long franchiseCentimes;

    @ElementCollection
    @CollectionTable(name = "policy_coverages", joinColumns = @JoinColumn(name = "policy_id"))
    @Column(name = "coverage")
    private List<String> coverages;

    @ElementCollection
    @CollectionTable(name = "policy_exclusions", joinColumns = @JoinColumn(name = "policy_id"))
    @Column(name = "exclusion")
    private List<String> exclusions;

    @Column(name = "document_url")
    private String documentUrl;

    @Column(name = "anonymized_summary", columnDefinition = "TEXT")
    private String anonymizedSummary;

    @Column(name = "vehicle_brand")
    private String vehicleBrand;

    @Column(name = "vehicle_model")
    private String vehicleModel;

    @Column(name = "vehicle_plate")
    private String vehiclePlate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
