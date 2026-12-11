package main.index.meprojectone;

import com.auth0.jwt.exceptions.JWTVerificationException;
import main.index.meprojectone.Utils.JwtUtil;
import main.index.meprojectone.config.JwtProperties;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.enums.UserType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil(new JwtProperties(
            "user-refresh-secret",
            "user-access-secret",
            "admin-refresh-secret",
            "admin-access-secret",
            1_800_000L,
            604_800_000L
    ));

    @Test
    void accessTokenRoundTrip() {
        User user = User.builder().id(7L).role(UserType.USER).build();
        JwtUtil.TokenPair pair = jwtUtil.createTokens(user);

        JwtUtil.Payload payload = jwtUtil.parseAccessToken(pair.accessToken());
        assertEquals(7L, payload.userId());
        assertEquals(UserType.USER, payload.role());
        assertTrue(pair.accessToken().length() > 20);
    }

    @Test
    void refreshTokenCannotBeUsedAsAccessToken() {
        User user = User.builder().id(8L).role(UserType.ADMIN).build();
        JwtUtil.TokenPair pair = jwtUtil.createTokens(user);

        assertThrows(JWTVerificationException.class, () -> jwtUtil.parseAccessToken(pair.refreshToken()));

        JwtUtil.Payload refreshPayload = jwtUtil.parseRefreshToken(pair.refreshToken());
        assertEquals(8L, refreshPayload.userId());
        assertEquals(UserType.ADMIN, refreshPayload.role());
    }

    @Test
    void tamperedTokenIsRejected() {
        User user = User.builder().id(9L).role(UserType.USER).build();
        String token = jwtUtil.createTokens(user).accessToken();
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertThrows(JWTVerificationException.class, () -> jwtUtil.parseAccessToken(tampered));
    }

    @Test
    void bearerPrefixIsResolved() {
        assertEquals("abc", JwtUtil.resolveToken("Bearer abc"));
        assertEquals("abc", JwtUtil.resolveToken(" abc "));
        assertFalse("".equals(JwtUtil.resolveToken(null)));
    }
}
