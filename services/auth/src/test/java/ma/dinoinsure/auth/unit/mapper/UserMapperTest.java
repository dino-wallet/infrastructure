package ma.dinoinsure.auth.unit.mapper;

import ma.dinoinsure.auth.dto.CreateOrUpdateUserDto;
import ma.dinoinsure.auth.mapper.UserMapper;
import ma.dinoinsure.auth.model.User;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private final UserMapper mapper = new UserMapper();

    @Test
    void toEntity_shouldMapAllFields() {
        var dto = new CreateOrUpdateUserDto("g-123", "test@test.com", "Test User", "http://pic.url");

        User entity = mapper.toEntity(dto);

        assertThat(entity.getGoogleId()).isEqualTo("g-123");
        assertThat(entity.getEmail()).isEqualTo("test@test.com");
        assertThat(entity.getName()).isEqualTo("Test User");
        assertThat(entity.getPictureUrl()).isEqualTo("http://pic.url");
    }

    @Test
    void toDto_shouldMapAllFields() {
        UUID id = UUID.randomUUID();
        User user = User.builder()
                .id(id)
                .email("test@test.com")
                .name("Test User")
                .pictureUrl("http://pic.url")
                .preferredLanguage("FR")
                .expoPushToken("expo-token-123")
                .build();

        var dto = mapper.toDto(user);

        assertThat(dto.id()).isEqualTo(id);
        assertThat(dto.email()).isEqualTo("test@test.com");
        assertThat(dto.name()).isEqualTo("Test User");
        assertThat(dto.preferredLanguage()).isEqualTo("FR");
        assertThat(dto.expoPushToken()).isEqualTo("expo-token-123");
    }
}
