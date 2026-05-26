package ma.dinoinsure.gateway.config;

import ma.dinoinsure.auth.v1.AuthServiceGrpcGrpc;
import ma.dinoinsure.chat.v1.ChatServiceGrpcGrpc;
import ma.dinoinsure.document.v1.DocumentServiceGrpcGrpc;
import ma.dinoinsure.policy.v1.PolicyServiceGrpcGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @GrpcClient("auth-service")
    private AuthServiceGrpcGrpc.AuthServiceGrpcBlockingStub authStub;

    @GrpcClient("document-service")
    private DocumentServiceGrpcGrpc.DocumentServiceGrpcBlockingStub documentStub;

    @GrpcClient("policy-service")
    private PolicyServiceGrpcGrpc.PolicyServiceGrpcBlockingStub policyStub;

    @GrpcClient("chat-service")
    private ChatServiceGrpcGrpc.ChatServiceGrpcStub chatStub;

    @Bean
    public AuthServiceGrpcGrpc.AuthServiceGrpcBlockingStub authServiceStub() {
        return authStub;
    }

    @Bean
    public DocumentServiceGrpcGrpc.DocumentServiceGrpcBlockingStub documentServiceStub() {
        return documentStub;
    }

    @Bean
    public PolicyServiceGrpcGrpc.PolicyServiceGrpcBlockingStub policyServiceStub() {
        return policyStub;
    }

    @Bean
    public ChatServiceGrpcGrpc.ChatServiceGrpcStub chatServiceStub() {
        return chatStub;
    }
}
