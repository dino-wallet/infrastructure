package ma.dinoinsure.auth.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.dinoinsure.auth.dto.*;
import ma.dinoinsure.auth.mapper.AuthGrpcMapper;
import ma.dinoinsure.auth.service.AuthService;
import ma.dinoinsure.auth.v1.*;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class AuthGrpcService extends AuthServiceGrpcGrpc.AuthServiceGrpcImplBase {

    private final AuthService authService;
    private final AuthGrpcMapper grpcMapper;

    @Override
    public void validateToken(ValidateTokenRequestGrpc request,
                              StreamObserver<ValidateTokenResponseGrpc> observer) {
        try {
            ValidateTokenDto dto = grpcMapper.toValidateTokenDto(request);
            ValidateTokenResultDto result = authService.validateToken(dto);
            observer.onNext(grpcMapper.toValidateTokenResponse(result));
            observer.onCompleted();
        } catch (Exception e) {
            log.error("validateToken error: {}", e.getMessage());
            observer.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
        }
    }

    @Override
    public void getUser(GetUserRequestGrpc request,
                        StreamObserver<UserResponseGrpc> observer) {
        try {
            GetUserDto dto = grpcMapper.toGetUserDto(request);
            UserDto result = authService.getUser(dto);
            observer.onNext(grpcMapper.toUserResponse(result));
            observer.onCompleted();
        } catch (Exception e) {
            log.error("getUser error: {}", e.getMessage());
            observer.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asException());
        }
    }

    @Override
    public void createOrUpdateUser(CreateOrUpdateUserRequestGrpc request,
                                   StreamObserver<UserResponseGrpc> observer) {
        try {
            CreateOrUpdateUserDto dto = grpcMapper.toCreateOrUpdateUserDto(request);
            UserDto result = authService.createOrUpdateUser(dto);
            observer.onNext(grpcMapper.toUserResponse(result));
            observer.onCompleted();
        } catch (Exception e) {
            log.error("createOrUpdateUser error: {}", e.getMessage());
            observer.onError(Status.INTERNAL.withDescription(e.getMessage()).asException());
        }
    }
}
