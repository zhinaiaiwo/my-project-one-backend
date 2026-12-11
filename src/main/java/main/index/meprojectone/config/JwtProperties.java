package main.index.meprojectone.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置，对应 application.yaml 中的 jwt-ps 节点。
 *
 * @param uAccPs 普通用户 accessToken 签名密钥
 * @param uRePs  普通用户 refreshToken 签名密钥
 * @param aAccPs 管理员 accessToken 签名密钥
 * @param aRePs  管理员 refreshToken 签名密钥
 * @param accTtl accessToken 有效期（毫秒）
 * @param reTtl  refreshToken 有效期（毫秒）
 */
@ConfigurationProperties(prefix = "jwt-ps")
public record JwtProperties(
        String uAccPs,
        String uRePs,
        String aAccPs,
        String aRePs,
        Long accTtl,
        Long reTtl
) {

    public JwtProperties {
        accTtl = accTtl == null || accTtl <= 0 ? 1_800_000L : accTtl;
        reTtl = reTtl == null || reTtl <= 0 ? 604_800_000L : reTtl;
    }

    public String accessSecret(boolean admin) {
        return admin ? aAccPs : uAccPs;
    }

    public String refreshSecret(boolean admin) {
        return admin ? aRePs : uRePs;
    }

    public String accessSecret(Integer role) {
        return accessSecret(role != null && role == 2);
    }

    public String refreshSecret(Integer role) {
        return refreshSecret(role != null && role == 2);
    }
}
