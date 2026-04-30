package com.tableorder.auth.config;

import com.tableorder.auth.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security 설정 클래스.
 *
 * <p>JWT 기반 무상태(Stateless) 인증을 구성하며, CORS, CSRF, 보안 헤더,
 * URL별 접근 권한을 설정한다.</p>
 *
 * <p>인증이 필요 없는 공개 엔드포인트:</p>
 * <ul>
 *   <li>{@code POST /api/v1/auth/admin/login} - 관리자 로그인</li>
 *   <li>{@code POST /api/v1/auth/table/login} - 테이블 로그인</li>
 *   <li>{@code POST /api/v1/auth/refresh} - 토큰 갱신</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /** CORS 허용 오리진 (application.yml에서 주입) */
    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    /**
     * Security Filter Chain을 구성한다.
     *
     * <ul>
     *   <li>CSRF 비활성화 (JWT 사용으로 불필요)</li>
     *   <li>세션 정책: STATELESS (서버에 세션 저장 안 함)</li>
     *   <li>보안 헤더: CSP, X-Frame-Options(DENY), HSTS 설정</li>
     *   <li>JWT 인증 필터를 UsernamePasswordAuthenticationFilter 앞에 배치</li>
     * </ul>
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'"))
                        .frameOptions(frame -> frame.deny())
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000))
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/admin/login").permitAll()
                        .requestMatchers("/api/v1/auth/table/login").permitAll()
                        .requestMatchers("/api/v1/auth/refresh").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * CORS 설정을 구성한다.
     * 허용 메서드: GET, POST, PUT, DELETE, OPTIONS
     * 허용 헤더: Authorization, Content-Type
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * 비밀번호 인코더 빈을 생성한다.
     * BCrypt 해싱 알고리즘 사용 (강도: 10).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
