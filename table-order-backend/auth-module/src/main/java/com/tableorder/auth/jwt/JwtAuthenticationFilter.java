package com.tableorder.auth.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT 인증 필터.
 *
 * <p>모든 HTTP 요청에서 Authorization 헤더의 Bearer 토큰을 추출하고,
 * 유효한 토큰이면 SecurityContext에 인증 정보를 설정한다.</p>
 *
 * <p>{@link OncePerRequestFilter}를 상속하여 요청당 한 번만 실행된다.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 요청에서 JWT 토큰을 추출하고 검증하여 인증 정보를 설정한다.
     *
     * <p>처리 흐름:</p>
     * <ol>
     *   <li>Authorization 헤더에서 Bearer 토큰 추출</li>
     *   <li>토큰 유효성 검증</li>
     *   <li>토큰에서 사용자 정보(userId, storeId, role, username) 추출</li>
     *   <li>SecurityContext에 인증 객체 설정</li>
     * </ol>
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);

        if (StringUtils.hasText(token) && jwtTokenProvider.validateToken(token)) {
            Long userId = jwtTokenProvider.getUserId(token);
            Long storeId = jwtTokenProvider.getStoreId(token);
            String role = jwtTokenProvider.getRole(token);
            String username = jwtTokenProvider.getUsername(token);

            JwtUserDetails userDetails = new JwtUserDetails(userId, storeId, username, role);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails, null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * HTTP 요청의 Authorization 헤더에서 Bearer 토큰을 추출한다.
     *
     * @param request HTTP 요청
     * @return 토큰 문자열, 없으면 null
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
