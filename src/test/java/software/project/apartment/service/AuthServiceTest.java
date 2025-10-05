package software.project.apartment.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.password.PasswordEncoder;
import software.project.apartment.dto.auth.LoginRequest;
import software.project.apartment.dto.auth.LoginResponse;
import software.project.apartment.entity.User;
import software.project.apartment.enums.Role;
import software.project.apartment.enums.Sex;
import software.project.apartment.exception.AuthException;
import software.project.apartment.exception.UserNotFound;
import software.project.apartment.repository.UserRepository;
import software.project.apartment.service.auth.AuthService;
import software.project.apartment.utils.JwtUtils;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private RedisTemplate<String, String> redis;

    @Mock
    private ValueOperations<String, String> valueOps;

    @Mock
    private PasswordEncoder encoder;

    private User mockUser;

    @InjectMocks
    private AuthService authService;


    @BeforeEach
    void setUp() {
        String username = "testUser";
        String password = "password123";
        UUID userId = UUID.randomUUID();

        this.mockUser =  User.builder()
                .id(userId)
                .username(username)
                .password(password)
                .role(Role.RENTER)
                .sex(Sex.MALE)
                .build();
    }

    @DisplayName("Login with correct credentials and return tokens")
    @Test
    void login_withCorrectCredentials_shouldReturnTrue() {
        LoginRequest request = new LoginRequest("testUser", "password123");

        when(userRepository.findByUsername(request.getUsername())).thenReturn(Optional.of(mockUser));
        when(jwtUtils.generateAccessToken(mockUser)).thenReturn("access-token");
        when(jwtUtils.generateRefreshToken(mockUser)).thenReturn("refresh-token");
        when(redis.opsForValue()).thenReturn(valueOps);

        LoginResponse response = authService.login(request);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());

        verify(redis.opsForValue()).set(
                eq("refresh:" + mockUser.getId()),
                eq("refresh-token"),
                anyLong(),
                eq(TimeUnit.DAYS));
    }

    @DisplayName("Login fails when user is not found")
    @Test
    void login_withNonExistentUser_shouldThrowUserNotFoundException() {
        LoginRequest request = new LoginRequest("not_exist", "password123");

        when(userRepository.findByUsername(request.getUsername())).thenReturn(Optional.empty());

        assertThrows(UserNotFound.class, () -> authService.login(request));
    }

    @DisplayName("Login fails when password is incorrect")
    @Test
    void login_withInvalidPassword_shouldThrowAuthException() {
        LoginRequest request = new LoginRequest("testUser", "wrong password");

        when(userRepository.findByUsername(request.getUsername())).thenReturn(Optional.of(mockUser));

        assertThrows(AuthException.class, () -> authService.login(request));
    }
}
