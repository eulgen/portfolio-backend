package com.portfolio.portfolio.security;

import com.portfolio.portfolio.exception.UnauthorizedException;
import com.portfolio.portfolio.entity.RefreshToken;
import com.portfolio.portfolio.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    public record Tokens(String accessToken, String refreshToken) {
    }

    private final AuthProperties props;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;
    private final RefreshTokenRepository refreshTokens;
    private final String passwordHash;
    private final SecureRandom random = new SecureRandom();

    AuthService(AuthProperties props, PasswordEncoder encoder, JwtEncoder jwtEncoder,
                RefreshTokenRepository refreshTokens) {
        this.props = props;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
        this.refreshTokens = refreshTokens;
        this.passwordHash = encoder.encode(props.adminPassword());
    }

    @Transactional
    public Tokens login(String email, String password) {
        // Le mot de passe est toujours vérifié, pour ne pas révéler si l'email existe
        boolean passwordOk = encoder.matches(password, passwordHash);
        if (!passwordOk || !props.adminEmail().equalsIgnoreCase(email)) {
            throw new UnauthorizedException("Email ou mot de passe incorrect");
        }
        refreshTokens.deleteExpired(Instant.now());
        return issue(UUID.randomUUID());
    }

    /** Rotation : le jeton présenté est révoqué et remplacé. */
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public Tokens refresh(String token) {
        RefreshToken current = find(token);
        Instant now = Instant.now();
        if (current.getRevokedAt() != null) {
            // Jeton déjà utilisé : vol possible, toute la famille est révoquée
            refreshTokens.revokeFamily(current.getFamilyId(), now);
            throw new UnauthorizedException("Session révoquée");
        }
        if (current.getExpiresAt().isBefore(now)) {
            throw new UnauthorizedException("Session expirée");
        }
        current.setRevokedAt(now);
        return issue(current.getFamilyId());
    }

    @Transactional
    public void logout(String token) {
        if (token == null) {
            return;
        }
        refreshTokens.findByTokenHash(hash(token))
                .ifPresent(t -> refreshTokens.revokeFamily(t.getFamilyId(), Instant.now()));
    }

    private RefreshToken find(String token) {
        if (token == null) {
            throw new UnauthorizedException("Refresh token manquant");
        }
        return refreshTokens.findByTokenHash(hash(token))
                .orElseThrow(() -> new UnauthorizedException("Refresh token invalide"));
    }

    private Tokens issue(UUID familyId) {
        Instant now = Instant.now();

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken entity = new RefreshToken();
        entity.setTokenHash(hash(refresh));
        entity.setFamilyId(familyId);
        entity.setExpiresAt(now.plus(props.refreshTtl()));
        refreshTokens.save(entity);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(SecurityConfig.ISSUER)
                .subject(props.adminEmail())
                .issuedAt(now)
                .expiresAt(now.plus(props.accessTtl()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String access = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Tokens(access, refresh);
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
