package software.project.apartment.config.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;
import software.project.apartment.config.AppProperties;
import software.project.apartment.config.jwt.JwtAuthenticationFilter;
import software.project.apartment.utils.JwtUtils;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig implements WebMvcConfigurer {
    private final AppProperties appProperties;
    private final JwtUtils jwtUtil;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        String prefix = appProperties.getApiPrefix();

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(prefix + "/login").permitAll()
                .requestMatchers(prefix + "/healthcheck").permitAll()
                .requestMatchers(prefix + "/swagger-ui/**").permitAll()
                .requestMatchers(prefix + "/landlord/dashboard/vnpay-result").permitAll()
                .requestMatchers(prefix + "/landlord/dashboard/vnpay-ipn").permitAll()
                .requestMatchers(prefix + "/contracts/renter/registration-forms").permitAll()
                .requestMatchers(prefix + "/landlord/dashboard/rooms").permitAll()
                .requestMatchers(prefix + "/landlord/dashboard/rooms/{id}").permitAll()
                .requestMatchers(prefix + "/landlord/dashboard/assets/room/{roomId}").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/*/api-docs/**").permitAll()
                .anyRequest().authenticated()
        ).addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        http.csrf(AbstractHttpConfigurer::disable);
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

//     config cors
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
