package ma.dinoinsure.auth.integration.grpc;

import ma.dinoinsure.auth.v1.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "grpc.server.in-process-name=test",
        "grpc.server.port=-1",
        "grpc.client.auth.address=in-process:test"
})
@Testcontainers
class AuthGrpcServiceIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("dino_auth_test")
            .withUsername("dino")
            .withPassword("dino_test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("jwt.secret", () -> "test-secret-key-minimum-256-bits-long-for-hmac-sha256-algorithm");
    }

    @GrpcClient("auth")
    private AuthServiceGrpcGrpc.AuthServiceGrpcBlockingStub stub;

    @Test
    void createOrUpdateUser_viaGrpc_shouldPersistAndReturn() {
        var request = CreateOrUpdateUserRequestGrpc.newBuilder()
                .setGoogleId("google-test-001")
                .setEmail("integration@test.com")
                .setName("Integration Test User")
                .build();

        var response = stub.createOrUpdateUser(request);

        assertThat(response.getId()).isNotEmpty();
        assertThat(response.getEmail()).isEqualTo("integration@test.com");
        assertThat(response.getName()).isEqualTo("Integration Test User");
    }

    @Test
    void createOrUpdateUser_viaGrpc_shouldUpdateWhenCalledTwice() {
        var firstRequest = CreateOrUpdateUserRequestGrpc.newBuilder()
                .setGoogleId("google-test-002")
                .setEmail("first@test.com")
                .setName("First Name")
                .build();

        var firstResponse = stub.createOrUpdateUser(firstRequest);
        String userId = firstResponse.getId();

        var secondRequest = CreateOrUpdateUserRequestGrpc.newBuilder()
                .setGoogleId("google-test-002")
                .setEmail("second@test.com")
                .setName("Updated Name")
                .build();

        var secondResponse = stub.createOrUpdateUser(secondRequest);

        assertThat(secondResponse.getId()).isEqualTo(userId);
        assertThat(secondResponse.getEmail()).isEqualTo("second@test.com");
        assertThat(secondResponse.getName()).isEqualTo("Updated Name");
    }
}
