package software.project.apartment.service.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import software.project.apartment.dto.auth.LoginRequest;
import software.project.apartment.dto.auth.LoginResponse;
import software.project.apartment.entity.User;
import software.project.apartment.exception.AuthException;
import software.project.apartment.exception.UserNotFound;
import software.project.apartment.repository.UserRepository;
import software.project.apartment.utils.JwtUtils;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;
    private final RedisTemplate<String, String> redis;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder encoder,
                       JwtUtils jwtUtils,
                       @Qualifier("redisTemplate") RedisTemplate<String, String> redis) {
        this.userRepository = userRepository;
        this.encoder = encoder;
        this.jwtUtils = jwtUtils;
        this.redis = redis;
    }

    @Value("${spring.redis.timeout}")
    private int timeOut;

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UserNotFound("User not found with username: " + request.getUsername()));

        if (!Objects.equals(request.getPassword(), user.getPassword())) {
            throw new AuthException("Invalid username or password");
        }

        String access = jwtUtils.generateAccessToken(user);
        String refresh = jwtUtils.generateRefreshToken(user);

        redis.opsForValue().set("refresh:" + user.getId(), refresh, timeOut, TimeUnit.DAYS);

        return new LoginResponse(access, refresh);
    }
}
