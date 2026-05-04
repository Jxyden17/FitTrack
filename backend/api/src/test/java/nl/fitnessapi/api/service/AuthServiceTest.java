package nl.fitnessapi.api.service;

import nl.fitnessapi.api.config.JwtProperties;
import nl.fitnessapi.api.dto.auth.request.LoginRequest;
import nl.fitnessapi.api.dto.auth.request.RegisterRequest;
import nl.fitnessapi.api.exception.AuthenticationFailedException;
import nl.fitnessapi.api.exception.ConflictException;
import nl.fitnessapi.api.model.RefreshToken;
import nl.fitnessapi.api.model.User;
import nl.fitnessapi.api.model.enums.UserRole;
import nl.fitnessapi.api.repository.interfaces.IAuthRepository;
import nl.fitnessapi.api.repository.interfaces.IRefreshTokenRepository;
import nl.fitnessapi.api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    private static final String STRONG_PASSWORD = "Welkom123";

    @Mock
    private IAuthRepository authRepository;

    @Mock
    private IRefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private JwtProperties jwtProperties;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerHashesPasswordAndSavesUserRoleAccount() {
        RegisterRequest request = new RegisterRequest("fit_user", STRONG_PASSWORD);
        when(authRepository.existsByUsername(request.username())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");
        when(authRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(3L);
            return user;
        });

        var response = authService.register(request);

        assertEquals(3L, response.id());
        assertEquals("fit_user", response.username());
        assertEquals(UserRole.USER, response.role());
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(authRepository).save(userCaptor.capture());
        assertEquals("encoded-password", userCaptor.getValue().getPasswordHash());
    }

    @Test
    void registerRejectsDuplicateUsername() {
        RegisterRequest request = new RegisterRequest("fit_user", STRONG_PASSWORD);
        when(authRepository.existsByUsername(request.username())).thenReturn(true);

        assertThrows(ConflictException.class, () -> authService.register(request));

        verify(authRepository, never()).save(any(User.class));
        verifyNoInteractions(refreshTokenRepository, jwtService, passwordEncoder);
    }

    @Test
    void registerCreatesOnlyUserWithoutAuthArtifacts() {
        RegisterRequest request = new RegisterRequest("fit_user", STRONG_PASSWORD);
        when(authRepository.existsByUsername(request.username())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");
        when(authRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(3L);
            return user;
        });

        authService.register(request);

        verify(authRepository).save(any(User.class));
        verifyNoInteractions(refreshTokenRepository, jwtService);
    }

    @Test
    void loginReturnsAccessTokenAndPersistsHashedRefreshToken() {
        User user = standardUser();
        when(authRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("welkom123", user.getPasswordHash())).thenReturn(true);
        when(jwtService.generateAccessToken(user)).thenReturn("access-token");
        when(jwtProperties.accessTokenExpirationSeconds()).thenReturn(900L);
        when(jwtProperties.refreshTokenExpirationSeconds()).thenReturn(604800L);

        var result = authService.login(new LoginRequest(user.getUsername(), "welkom123"));

        assertEquals("access-token", result.response().accessToken());
        assertEquals("Bearer", result.response().tokenType());
        assertNotNull(result.refreshToken());
        ArgumentCaptor<RefreshToken> tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(tokenCaptor.capture());
        assertEquals(user.getId(), tokenCaptor.getValue().getUserId());
        assertNotEquals(result.refreshToken(), tokenCaptor.getValue().getTokenHash());
    }

    @Test
    void refreshRotatesRefreshTokenAndReturnsNewAccessToken() {
        User user = standardUser();
        RefreshToken storedToken = new RefreshToken();
        storedToken.setId(9L);
        storedToken.setUserId(user.getId());
        storedToken.setTokenHash("hashed-old-token");
        storedToken.setExpiresAt(LocalDateTime.now().plusDays(1));
        storedToken.setRevoked(false);
        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(storedToken));
        when(authRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(user)).thenReturn("new-access-token");
        when(jwtProperties.accessTokenExpirationSeconds()).thenReturn(900L);
        when(jwtProperties.refreshTokenExpirationSeconds()).thenReturn(604800L);

        var result = authService.refresh("old-refresh-token");

        assertEquals("new-access-token", result.response().accessToken());
        assertNotNull(result.refreshToken());
        verify(refreshTokenRepository).revoke(storedToken);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void logoutRevokesPresentedRefreshTokenWhenItExists() {
        RefreshToken storedToken = new RefreshToken();
        storedToken.setId(11L);
        storedToken.setUserId(1L);
        storedToken.setTokenHash("hashed-refresh-token");
        storedToken.setExpiresAt(LocalDateTime.of(2026, 4, 20, 10, 0));
        storedToken.setRevoked(false);
        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(storedToken));

        authService.logout("refresh-token");

        verify(refreshTokenRepository).revoke(storedToken);
    }

    @Test
    void loginRejectsInvalidCredentials() {
        User user = standardUser();
        when(authRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("welkom123", user.getPasswordHash())).thenReturn(false);

        assertThrows(AuthenticationFailedException.class,
                () -> authService.login(new LoginRequest(user.getUsername(), "welkom123")));
    }

    private User standardUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("emma_user");
        user.setPasswordHash("encoded-password");
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.of(2026, 4, 19, 9, 0));
        user.setUpdatedAt(LocalDateTime.of(2026, 4, 19, 9, 5));
        return user;
    }
}


