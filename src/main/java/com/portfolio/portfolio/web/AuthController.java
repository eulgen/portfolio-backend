package com.portfolio.portfolio.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.portfolio.portfolio.security.AuthProperties;
import com.portfolio.portfolio.security.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentification")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String COOKIE = "refresh_token";

    public record LoginRequest(@NotBlank String email, @NotBlank @Size(max = 72) String password) {
    }

    public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
    }

    private final AuthService auth;
    private final AuthProperties props;

    @Operation(summary = "Se connecter", description = "Renvoie un access token et pose le refresh token en cookie HttpOnly.")
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return respond(auth.login(request.email(), request.password()));
    }

    @Operation(summary = "Renouveler les jetons", description = "Utilise le cookie refresh_token, à usage unique.")
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@CookieValue(name = COOKIE, required = false) String token) {
        return respond(auth.refresh(token));
    }

    @Operation(summary = "Se déconnecter", description = "Révoque les refresh tokens de la connexion. Réussit même sans cookie.")
    @PostMapping("/logout")
    @ApiResponse(responseCode = "204", description = "Déconnecté")
    public ResponseEntity<Void> logout(@CookieValue(name = COOKIE, required = false) String token) {
        auth.logout(token);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString())
                .build();
    }

    @Operation(summary = "Administrateur connecté")
    @GetMapping("/me")
    @SecurityRequirement(name = "bearer")
    public Map<String, String> me(Authentication authentication) {
        return Map.of("email", authentication.getName());
    }

    private ResponseEntity<TokenResponse> respond(AuthService.Tokens tokens) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(tokens.refreshToken(), props.refreshTtl()).toString())
                .body(new TokenResponse(tokens.accessToken(), "Bearer", props.accessTtl().toSeconds()));
    }

    private ResponseCookie cookie(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE, value)
                .httpOnly(true)
                .secure(props.cookieSecure())
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
    }
}
