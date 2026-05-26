package ma.dinoinsure.policy.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.dinoinsure.policy.dto.*;
import ma.dinoinsure.policy.mapper.PolicyGrpcMapper;
import ma.dinoinsure.policy.service.PolicyService;
import ma.dinoinsure.policy.v1.*;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class PolicyGrpcService extends PolicyServiceGrpcGrpc.PolicyServiceGrpcImplBase {

    private final PolicyService policyService;
    private final PolicyGrpcMapper grpcMapper;

    @Override
    public void createPolicy(CreatePolicyRequestGrpc request,
                             StreamObserver<PolicyResponseGrpc> observer) {
        try {
            CreatePolicyDto dto = grpcMapper.toCreateDto(request);
            PolicyDto result = policyService.createPolicy(dto);
            observer.onNext(grpcMapper.toProto(result));
            observer.onCompleted();
        } catch (Exception e) {
            log.error("createPolicy error: {}", e.getMessage());
            observer.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
        }
    }

    @Override
    public void updatePolicy(UpdatePolicyRequestGrpc request,
                             StreamObserver<PolicyResponseGrpc> observer) {
        try {
            UpdatePolicyDto dto = grpcMapper.toUpdateDto(request);
            PolicyDto result = policyService.updatePolicy(dto);
            observer.onNext(grpcMapper.toProto(result));
            observer.onCompleted();
        } catch (Exception e) {
            log.error("updatePolicy error: {}", e.getMessage());
            observer.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asException());
        }
    }

    @Override
    public void getPolicy(GetPolicyRequestGrpc request,
                          StreamObserver<PolicyResponseGrpc> observer) {
        try {
            GetPolicyDto dto = grpcMapper.toGetDto(request);
            PolicyDto result = policyService.getPolicy(dto);
            observer.onNext(grpcMapper.toProto(result));
            observer.onCompleted();
        } catch (Exception e) {
            log.error("getPolicy error: {}", e.getMessage());
            observer.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asException());
        }
    }

    @Override
    public void getUserPolicies(GetUserPoliciesRequestGrpc request,
                                StreamObserver<GetUserPoliciesResponseGrpc> observer) {
        try {
            GetUserPoliciesDto dto = grpcMapper.toGetUserPoliciesDto(request);
            List<PolicyDto> policies = policyService.getUserPolicies(dto);
            observer.onNext(GetUserPoliciesResponseGrpc.newBuilder()
                    .addAllPolicies(policies.stream().map(grpcMapper::toProto).toList())
                    .build());
            observer.onCompleted();
        } catch (Exception e) {
            log.error("getUserPolicies error: {}", e.getMessage());
            observer.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
        }
    }

    @Override
    public void deletePolicy(DeletePolicyRequestGrpc request,
                             StreamObserver<DeletePolicyResponseGrpc> observer) {
        try {
            DeletePolicyDto dto = grpcMapper.toDeleteDto(request);
            boolean success = policyService.deletePolicy(dto);
            observer.onNext(DeletePolicyResponseGrpc.newBuilder().setSuccess(success).build());
            observer.onCompleted();
        } catch (Exception e) {
            log.error("deletePolicy error: {}", e.getMessage());
            observer.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asException());
        }
    }
}
