package ma.dinoinsure.gateway.controller;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import ma.dinoinsure.auth.v1.AuthServiceGrpcGrpc;
import ma.dinoinsure.auth.v1.CreateOrUpdateUserRequestGrpc;
import ma.dinoinsure.auth.v1.UserResponseGrpc;
import ma.dinoinsure.gateway.dto.rest.AuthResponse;
import ma.dinoinsure.gateway.dto.rest.GoogleAuthRequest;
import ma.dinoinsure.gateway.dto.rest.UserRestResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@Slf4j
public class AuthController {

    private final AuthServiceGrpcGrpc.AuthServiceGrpcBlockingStub authStub;
    private final String jwtSecret;
    private final String googleClientId;

    public AuthController(AuthServiceGrpcGrpc.AuthServiceGrpcBlockingStub authStub,
                          @Value("${jwt.secret}") String jwtSecret,
                          @Value("${google.client-id}") String googleClientId) {
        this.authStub = authStub;
        this.jwtSecret = jwtSecret;
        this.googleClientId = googleClientId;
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(@RequestBody GoogleAuthRequest body) throws Exception {
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(googleClientId))
                .build();

        GoogleIdToken idToken = verifier.verify(body.idToken());
        if (idToken == null) {
            return ResponseEntity.status(401).build();
        }

        GoogleIdToken.Payload payload = idToken.getPayload();

        UserResponseGrpc user = authStub.createOrUpdateUser(
                CreateOrUpdateUserRequestGrpc.newBuilder()
                        .setGoogleId(payload.getSubject())
                        .setEmail(payload.getEmail())
                        .setName((String) payload.get("name"))
                        .setPictureUrl((String) payload.get("picture"))
                        .build()
        );

        String accessToken = generateJwt(user.getId(), user.getEmail(), 3600);
        String refreshToken = generateJwt(user.getId(), user.getEmail(), 2592000);

        return ResponseEntity.ok(new AuthResponse(
                accessToken,
                refreshToken,
                new UserRestResponse(user.getId(), user.getEmail(), user.getName(),
                        user.getPictureUrl(), user.getPreferredLanguage())
        ));
    }

    private String generateJwt(String userId, String email, long expirySeconds) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(userId)
                .claim("email", email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirySeconds * 1000))
                .signWith(key)
                .compact();
    }
}
