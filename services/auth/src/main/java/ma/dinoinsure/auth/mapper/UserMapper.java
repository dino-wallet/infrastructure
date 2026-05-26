package ma.dinoinsure.auth.mapper;

import ma.dinoinsure.auth.dto.CreateOrUpdateUserDto;
import ma.dinoinsure.auth.dto.UserDto;
import ma.dinoinsure.auth.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(CreateOrUpdateUserDto dto) {
        return User.builder()
                .googleId(dto.googleId())
                .email(dto.email())
                .name(dto.name())
                .pictureUrl(dto.pictureUrl())
                .build();
    }

    public UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getPictureUrl(),
                user.getPreferredLanguage(),
                user.getExpoPushToken()
        );
    }
}
