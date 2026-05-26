package ma.dinoinsure.auth.mapper;

import ma.dinoinsure.auth.dto.*;
import ma.dinoinsure.auth.v1.*;
import org.springframework.stereotype.Component;

@Component
public class AuthGrpcMapper {

    public ValidateTokenDto toValidateTokenDto(ValidateTokenRequestGrpc request) {
        return new ValidateTokenDto(request.getToken());
    }

    public ValidateTokenResponseGrpc toValidateTokenResponse(ValidateTokenResultDto dto) {
        ValidateTokenResponseGrpc.Builder builder = ValidateTokenResponseGrpc.newBuilder()
                .setValid(dto.valid());
        if (dto.userId() != null) builder.setUserId(dto.userId());
        if (dto.email() != null) builder.setEmail(dto.email());
        return builder.build();
    }

    public GetUserDto toGetUserDto(GetUserRequestGrpc request) {
        return new GetUserDto(request.getUserId());
    }

    public CreateOrUpdateUserDto toCreateOrUpdateUserDto(CreateOrUpdateUserRequestGrpc request) {
        return new CreateOrUpdateUserDto(
                request.getGoogleId(),
                request.getEmail(),
                request.getName(),
                request.getPictureUrl()
        );
    }

    public UserResponseGrpc toUserResponse(UserDto dto) {
        UserResponseGrpc.Builder builder = UserResponseGrpc.newBuilder()
                .setId(dto.id().toString())
                .setEmail(dto.email())
                .setName(dto.name());
        if (dto.pictureUrl() != null) builder.setPictureUrl(dto.pictureUrl());
        if (dto.preferredLanguage() != null) builder.setPreferredLanguage(dto.preferredLanguage());
        if (dto.expoPushToken() != null) builder.setExpoPushToken(dto.expoPushToken());
        return builder.build();
    }
}
