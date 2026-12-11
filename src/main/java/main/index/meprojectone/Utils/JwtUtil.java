package main.index.meprojectone.Utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.config.JwtProperties;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.enums.UserType;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * JWT 工具：签发、校验 accessToken / refreshToken。
 * <p>
 * token 中只保存 userId、role、type，不保存任何敏感信息。
 */
@Component
@RequiredArgsConstructor
public class JwtUtil {

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_ROLE = "role";
    public static final String CLAIM_TYPE = "typ";

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private final JwtProperties properties;

    /** 登录成功后签发一对 token。 */
    public TokenPair createTokens(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("登录用户不能为空");
        }
        Integer role = user.getRole() == null ? UserType.USER.getValue() : user.getRole().getValue();
        long now = System.currentTimeMillis();
        long accessTtl = properties.accTtl();
        long refreshTtl = properties.reTtl();

        String accessToken = JWT.create()
                .withClaim(CLAIM_USER_ID, user.getId())
                .withClaim(CLAIM_ROLE, role)
                .withClaim(CLAIM_TYPE, TYPE_ACCESS)
                .withIssuedAt(new Date(now))
                .withExpiresAt(new Date(now + accessTtl))
                .sign(Algorithm.HMAC256(properties.accessSecret(role)));

        String refreshToken = JWT.create()
                .withClaim(CLAIM_USER_ID, user.getId())
                .withClaim(CLAIM_ROLE, role)
                .withClaim(CLAIM_TYPE, TYPE_REFRESH)
                .withIssuedAt(new Date(now))
                .withExpiresAt(new Date(now + refreshTtl))
                .sign(Algorithm.HMAC256(properties.refreshSecret(role)));

        return new TokenPair(accessToken, refreshToken, accessTtl, refreshTtl);
    }

    /** 校验 accessToken，返回调用者身份。 */
    public Payload parseAccessToken(String token) {
        return parse(token, TYPE_ACCESS);
    }

    /** 校验 refreshToken，返回调用者身份。 */
    public Payload parseRefreshToken(String token) {
        return parse(token, TYPE_REFRESH);
    }

    private Payload parse(String token, String expectedType) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("请先登录");
        }
        // 先不验签读取 role，仅用于选择对应的签名密钥，真正的签名校验在 verify 中完成。
        DecodedJWT decoded = JWT.decode(token);
        Long userId = decoded.getClaim(CLAIM_USER_ID).asLong();
        Long role = decoded.getClaim(CLAIM_ROLE).asLong();
        if (userId == null || role == null) {
            throw new JWTVerificationException("token 缺少必要信息");
        }
        String secret = TYPE_REFRESH.equals(expectedType)
                ? properties.refreshSecret(role.intValue())
                : properties.accessSecret(role.intValue());
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret)).build();
        DecodedJWT verified = verifier.verify(token);
        String type = verified.getClaim(CLAIM_TYPE).asString();
        if (!expectedType.equals(type)) {
            throw new JWTVerificationException("token 类型错误");
        }
        return new Payload(verified.getClaim(CLAIM_USER_ID).asLong(), UserType.fromValue(role.intValue()));
    }

    /** 从 Authorization 头取 token，兼容 "Bearer xxx"。 */
    public static String resolveToken(String authorizationHeader) {
        if (authorizationHeader == null) {
            return null;
        }
        String header = authorizationHeader.trim();
        if (header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return header.substring(7).trim();
        }
        return header.isEmpty() ? null : header;
    }

    /**
     * 调用者身份。
     *
     * @param userId 用户主键
     * @param role   用户角色
     */
    public record Payload(Long userId, UserType role) {
    }

    /**
     * 登录返回的 token 对，同时返回有效期（毫秒），方便前端安排刷新。
     */
    public record TokenPair(String accessToken, String refreshToken, long accessExpiresIn, long refreshExpiresIn) {
    }
}
