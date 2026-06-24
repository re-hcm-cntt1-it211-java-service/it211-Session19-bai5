package com.example.bt5.security;

import com.example.bt5.model.UserAccount;
import com.example.bt5.service.JwtService;
import com.example.bt5.service.UserAccountService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserAccountService userAccountService;
    private final JsonAuthenticationEntryPoint authenticationEntryPoint;

    public JwtAuthenticationFilter(JwtService jwtService, UserAccountService userAccountService, JsonAuthenticationEntryPoint authenticationEntryPoint) {
        this.jwtService = jwtService;
        this.userAccountService = userAccountService;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);
        try {
            Claims claims = jwtService.parseAccessToken(token);
            String username = claims.getSubject();
            Instant issuedAt = claims.getIssuedAt().toInstant();
            UserAccount user = userAccountService.getByUsername(username);

            if (!userAccountService.isTokenIssuedAfterRevocation(user, issuedAt)) {
                throw new CredentialsExpiredException("Phiên truy cập đã bị thu hồi. Vui lòng đăng nhập lại.");
            }

            @SuppressWarnings("unchecked")
            List<String> roles = claims.get("roles", List.class);

            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    roles.stream().map(SimpleGrantedAuthority::new).toList()
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (ExpiredJwtException exception) {
            authenticationEntryPoint.commence(request, response, new CredentialsExpiredException("Access Token đã hết hạn."));
        } catch (JwtException | IllegalArgumentException exception) {
            authenticationEntryPoint.commence(request, response, new BadCredentialsException("Access Token không hợp lệ hoặc chữ ký đã bị chỉnh sửa."));
        } catch (org.springframework.security.core.AuthenticationException exception) {
            authenticationEntryPoint.commence(request, response, exception);
        }
    }
}
