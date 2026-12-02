package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.security.JwtUtil;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

// The token UserService issues carries the email, role and account id, and is rejected if changed or expired
public class JwtUtilTest
{
    // A test-only key; the real one is jwt.secret in application.properties
    private static final String TEST_SECRET = "dGVzdC1vbmx5LXNlY3JldC1rZXktZm9yLXVuaXQtdGVzdHMtMzJieXRlcw==";

    private JwtUtil jwtUtil;

    private final User driver = User.builder().id(7L).email("driver.test@urbanglide.com")
            .password("not-used").role("ROLE_DRIVER").build();

    @BeforeEach
    void setUp()
    {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secretKey", TEST_SECRET);
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", 60_000L);
    }

    @Test
    void testTokenCarriesEmailRoleAndUid()
    {
        String token = jwtUtil.generateToken(driver);

        assertEquals("driver.test@urbanglide.com", jwtUtil.extractUsername(token));
        assertEquals("ROLE_DRIVER", jwtUtil.extractRole(token));
        assertEquals(7L, jwtUtil.extractUid(token));
    }

    @Test
    void testChangedTokenIsRejected()
    {
        String token = jwtUtil.generateToken(driver);
        String[] parts = token.split("\\.");
        // Swap in a payload that claims to be an admin, keeping the original signature
        String fakePayload = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"sub\":\"driver.test@urbanglide.com\",\"role\":\"ROLE_ADMIN\",\"uid\":7}".getBytes());
        String tampered = parts[0] + "." + fakePayload + "." + parts[2];

        assertThrows(JwtException.class, () -> jwtUtil.extractRole(tampered));
    }

    @Test
    void testTokenSignedWithAnotherKeyIsRejected()
    {
        JwtUtil other = new JwtUtil();
        ReflectionTestUtils.setField(other, "secretKey", "YW5vdGhlci1rZXktdGhhdC1pcy1hbHNvLTMyLWJ5dGVzLWxvbmc=");
        ReflectionTestUtils.setField(other, "jwtExpiration", 60_000L);
        String foreign = other.generateToken(driver);

        assertThrows(JwtException.class, () -> jwtUtil.extractUsername(foreign));
    }

    @Test
    void testExpiredTokenIsRejected()
    {
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", -1_000L);
        String expired = jwtUtil.generateToken(driver);

        assertThrows(ExpiredJwtException.class, () -> jwtUtil.extractUsername(expired));
    }
}
