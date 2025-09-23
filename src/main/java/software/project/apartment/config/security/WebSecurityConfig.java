package software.project.apartment.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import software.project.apartment.config.AppProperties;
import software.project.apartment.config.jwt.JwtAuthenticationFilter;
import software.project.apartment.utils.JwtUtils;

@Configuration
@RequiredArgsConstructor
public class WebSecurityConfig {
    private final AppProperties appProperties;
    private final JwtUtils jwtUtil;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        String prefix = appProperties.getApiPrefix();

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(prefix + "/login").permitAll()
                .requestMatchers(prefix + "/healthcheck").permitAll()
                .requestMatchers(prefix + "/swagger-ui/**").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/*/api-docs/**").permitAll()
                .anyRequest().authenticated()
        ).addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        http.csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
