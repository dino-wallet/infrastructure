package ma.dinoinsure.gateway.unit.mapper;

import ma.dinoinsure.common.v1.Money;
import ma.dinoinsure.common.v1.PolicyType;
import ma.dinoinsure.gateway.mapper.PolicyRestMapper;
import ma.dinoinsure.policy.v1.PolicyResponseGrpc;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PolicyRestMapperTest {

    private final PolicyRestMapper mapper = new PolicyRestMapper();

    @Test
    void toRestResponse_shouldMapAllFields() {
        long endDateUnix = LocalDate.now().plusDays(45).atStartOfDay(ZoneOffset.UTC).toEpochSecond();

        var grpc = PolicyResponseGrpc.newBuilder()
                .setId("pol-123")
                .setUserId("user-1")
                .setInsurerName("Wafa Assurance")
                .setPolicyType(PolicyType.POLICY_TYPE_AUTO)
                .setPolicyNumber("WA-001")
                .setEndDateUnix(endDateUnix)
                .setAnnualPremium(Money.newBuilder().setAmountCentimes(420000).setCurrency("MAD").build())
                .setFranchise(Money.newBuilder().setAmountCentimes(200000).setCurrency("MAD").build())
                .addAllCoverages(List.of("RC", "Vol"))
                .addAllExclusions(List.of("DUI"))
                .build();

        var response = mapper.toRestResponse(grpc);

        assertThat(response.id()).isEqualTo("pol-123");
        assertThat(response.insurerName()).isEqualTo("Wafa Assurance");
        assertThat(response.policyType()).isEqualTo("AUTO");
        assertThat(response.annualPremiumCentimes()).isEqualTo(420000L);
        assertThat(response.daysUntilExpiry()).isBetween(44, 46);
        assertThat(response.expiryStatus()).isEqualTo("WARNING");
    }

    @Test
    void toRestResponse_shouldComputeExpiredStatus() {
        long pastDateUnix = LocalDate.now().minusDays(5).atStartOfDay(ZoneOffset.UTC).toEpochSecond();

        var grpc = PolicyResponseGrpc.newBuilder()
                .setId("pol-456")
                .setInsurerName("Allianz")
                .setPolicyType(PolicyType.POLICY_TYPE_HOME)
                .setEndDateUnix(pastDateUnix)
                .setAnnualPremium(Money.newBuilder().setAmountCentimes(0).build())
                .setFranchise(Money.newBuilder().setAmountCentimes(0).build())
                .build();

        var response = mapper.toRestResponse(grpc);

        assertThat(response.expiryStatus()).isEqualTo("EXPIRED");
        assertThat(response.daysUntilExpiry()).isNegative();
    }

    @Test
    void toRestResponse_shouldComputeOkStatus() {
        long futureDateUnix = LocalDate.now().plusDays(90).atStartOfDay(ZoneOffset.UTC).toEpochSecond();

        var grpc = PolicyResponseGrpc.newBuilder()
                .setId("pol-789")
                .setInsurerName("Atlanta")
                .setPolicyType(PolicyType.POLICY_TYPE_TRAVEL)
                .setEndDateUnix(futureDateUnix)
                .setAnnualPremium(Money.newBuilder().setAmountCentimes(0).build())
                .setFranchise(Money.newBuilder().setAmountCentimes(0).build())
                .build();

        var response = mapper.toRestResponse(grpc);

        assertThat(response.expiryStatus()).isEqualTo("OK");
    }
}
