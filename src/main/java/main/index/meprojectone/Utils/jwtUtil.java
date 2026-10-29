package main.index.meprojectone.Utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.stereotype.Component;

import java.util.Date;


@Component
public class jwtUtil {

//    private static final String KEY = "your-256-bit-secret-your-256-bit-secret";
    private static final String CLAIM_USER_ID = "userId";

//    private static final Algorithm ALGORITHM = Algorithm.HMAC256(KEY);
//    private static final JWTVerifier VERIFIER = JWT.require(Algorithm.HMAC256(KEY)).build();

    /**
     * 生成 token：只放 userId，10 天有效期
     */
    public static String genToken(Long userId, String UserKey, Long TimeOut) {
        if (userId == null) {
            throw new IllegalArgumentException("userId 不能为空");
        }
        return JWT.create()
                .withClaim(CLAIM_USER_ID, userId)
                .withExpiresAt(new Date(System.currentTimeMillis() + TimeOut))
                .sign(Algorithm.HMAC256(UserKey));
    }

    /**
     * 校验 + 解析，返回 userId
     * 失败时抛异常，由 GlobalExceptionHandler 统一处理：
     * - token 为空          → IllegalArgumentException("请先登录")
     * - 过期                → TokenExpiredException
     * - 签名/格式错误        → JWTVerificationException
     */
    public static Long parseToken(String token, String UserKey) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("请先登录");
        }
        return JWT.require(Algorithm.HMAC256(UserKey)).build().verify(token)
                .getClaim(CLAIM_USER_ID)
                .asLong();
    }

    /**
     * 从 Authorization 头取 token，兼容 "Bearer xxx"
     */
    public static String resolveToken(String authorizationHeader) {
        if (authorizationHeader == null) return null;
        String h = authorizationHeader.trim();
        if (h.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return h.substring(7).trim();
        }
        return h.isEmpty() ? null : h;
    }
}