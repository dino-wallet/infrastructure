package ma.dinoinsure.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.dinoinsure.auth.dto.*;
import ma.dinoinsure.auth.mapper.UserMapper;
import ma.dinoinsure.auth.model.User;
import ma.dinoinsure.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Value("${jwt.secret}")
    private String jwtSecret;

    public ValidateTokenResultDto validateToken(ValidateTokenDto dto) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(dto.token())
                    .getPayload();

            String userId = claims.getSubject();
            String email = claims.get("email", String.class);
            return new ValidateTokenResultDto(true, userId, email);
        } catch (Exception e) {
            log.debug("Token validation failed: {}", e.getMessage());
            return new ValidateTokenResultDto(false, null, null);
        }
    }

    @Transactional(readOnly = true)
    public UserDto getUser(GetUserDto dto) {
        User user = userRepository.findById(UUID.fromString(dto.userId()))
                .orElseThrow(() -> new RuntimeException("User not found: " + dto.userId()));
        return userMapper.toDto(user);
    }

    public UserDto createOrUpdateUser(CreateOrUpdateUserDto dto) {
        User user = userRepository.findByGoogleId(dto.googleId())
                .map(existing -> {
                    existing.setEmail(dto.email());
                    existing.setName(dto.name());
                    existing.setPictureUrl(dto.pictureUrl());
                    return existing;
                })
                .orElseGet(() -> userMapper.toEntity(dto));
        return userMapper.toDto(userRepository.save(user));
    }
}
