package com.example.bt5;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class AuthFlowIntegrationTest {
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Value("${app.jwt.secret}")
    private String secret;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @Test
    void accessTokenHetHanPhaiTra401ThanThien() throws Exception {
        String expiredToken = Jwts.builder()
                .subject("employee")
                .claim("roles", List.of("ROLE_USER"))
                .claim("sid", "expired-session")
                .issuedAt(Date.from(Instant.now().minus(Duration.ofMinutes(10))))
                .expiration(Date.from(Instant.now().minus(Duration.ofMinutes(1))))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();

        mockMvc.perform(get("/api/hr/profile")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Access Token đã hết hạn."));
    }

    @Test
    void refreshTokenDaBiThuHoiPhaiTra401() throws Exception {
        Tokens loginResponse = loginAsEmployee();

        mockMvc.perform(post("/api/auth/revoke-all")
                        .with(csrf())
                        .header("Authorization", "Bearer " + loginResponse.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã thu hồi toàn bộ phiên làm việc của chính bạn."));

        mockMvc.perform(post("/api/auth/refresh")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(loginResponse.refreshToken())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void tokenSaiDinhDangHoacSaiChuKyPhaiTra401() throws Exception {
        mockMvc.perform(get("/api/hr/profile")
                        .header("Authorization", "Bearer token_bi_sua_chu_ky"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Access Token không hợp lệ hoặc chữ ký đã bị chỉnh sửa."));
    }

    private Tokens loginAsEmployee() throws Exception {
        String responseBody = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "employee",
                                  "password": "employee123",
                                  "deviceId": "web-chrome"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        var node = objectMapper.readTree(responseBody);
        return new Tokens(node.get("accessToken").asText(), node.get("refreshToken").asText());
    }

    private record Tokens(String accessToken, String refreshToken) {
    }
}
