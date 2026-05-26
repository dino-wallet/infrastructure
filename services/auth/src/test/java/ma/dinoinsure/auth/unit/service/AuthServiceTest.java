package ma.dinoinsure.auth.unit.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import ma.dinoinsure.auth.dto.*;
import ma.dinoinsure.auth.mapper.UserMapper;
import ma.dinoinsure.auth.model.User;
import ma.dinoinsure.auth.repository.UserRepository;
import ma.dinoinsure.auth.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @InjectMocks
    private AuthService authService;

    private static final String JWT_SECRET = "test-secret-key-minimum-256-bits-long-for-hmac-sha256-algorithm";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "jwtSecret", JWT_SECRET);
    }

    @Test
    void validateToken_shouldReturnValid_whenTokenIsCorrect() {
        SecretKey key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject("user-123")
                .claim("email", "test@test.com")
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();

        var result = authService.validateToken(new ValidateTokenDto(token));

        assertThat(result.valid()).isTrue();
        assertThat(result.userId()).isEqualTo("user-123");
        assertThat(result.email()).isEqualTo("test@test.com");
    }

    @Test
    void validateToken_shouldReturnInvalid_whenTokenIsExpired() {
        SecretKey key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject("user-123")
                .expiration(new Date(System.currentTimeMillis() - 1000))
                .signWith(key)
                .compact();

        var result = authService.validateToken(new ValidateTokenDto(token));

        assertThat(result.valid()).isFalse();
    }

    @Test
    void getUser_shouldReturnDto_whenUserExists() {
        UUID userId = UUID.randomUUID();
        User user = User.builder().id(userId).email("test@test.com").name("Test").build();
        UserDto expected = new UserDto(userId, "test@test.com", "Test", null, "FR", null);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(expected);

        var result = authService.getUser(new GetUserDto(userId.toString()));

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void getUser_shouldThrow_whenUserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.getUser(new GetUserDto(userId.toString())))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void createOrUpdateUser_shouldCreateUser_whenGoogleIdNotExists() {
        var dto = new CreateOrUpdateUserDto("google-123", "new@test.com", "New User", null);
        User entity = User.builder().googleId("google-123").email("new@test.com").name("New User").build();
        User saved = User.builder().id(UUID.randomUUID()).googleId("google-123").email("new@test.com").name("New User").build();
        UserDto expected = new UserDto(saved.getId(), "new@test.com", "New User", null, "FR", null);

        when(userRepository.findByGoogleId("google-123")).thenReturn(Optional.empty());
        when(userMapper.toEntity(dto)).thenReturn(entity);
        when(userRepository.save(entity)).thenReturn(saved);
        when(userMapper.toDto(saved)).thenReturn(expected);

        var result = authService.createOrUpdateUser(dto);

        assertThat(result).isEqualTo(expected);
        verify(userRepository).save(entity);
    }

    @Test
    void createOrUpdateUser_shouldUpdateUser_whenGoogleIdExists() {
        UUID userId = UUID.randomUUID();
        var dto = new CreateOrUpdateUserDto("google-123", "updated@test.com", "Updated Name", null);
        User existing = User.builder().id(userId).googleId("google-123").email("old@test.com").name("Old Name").build();
        UserDto expected = new UserDto(userId, "updated@test.com", "Updated Name", null, "FR", null);

        when(userRepository.findByGoogleId("google-123")).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);
        when(userMapper.toDto(existing)).thenReturn(expected);

        var result = authService.createOrUpdateUser(dto);

        assertThat(result.email()).isEqualTo("updated@test.com");
        verify(userRepository).save(existing);
        verify(userMapper, never()).toEntity(any());
    }
}
