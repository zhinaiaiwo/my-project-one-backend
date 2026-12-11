package main.index.meprojectone.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendVerificationCodeUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    /** 去掉容易混淆的 0/O/1/I */
    private static final String CHAR_POOL = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final String CODE_LOCK_KEY = "code:lock:";

    @Value("${spring.mail.username}")
    private String myEmail;

    private final JavaMailSender mailSender;
    private final RedisUtil redisUtil;

    /** 生成 8 位家庭 / 管理员邀请码。 */
    public String inviteCode() {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            sb.append(CHAR_POOL.charAt(RANDOM.nextInt(CHAR_POOL.length())));
        }
        return sb.toString();
    }

    /** 生成 6 位数字验证码（允许 0 开头）。 */
    public String VerificationCode() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    /**
     * 发送邮箱验证码：同一个邮箱 60 秒内只能发送一次，验证码 5 分钟有效。
     */
    public void SendVerificationCode(String email) {

        if (!StringUtils.hasText(myEmail) || !StringUtils.hasText(email)) {
            throw new main.index.meprojectone.expception.BizException("邮箱服务未配置，暂时无法发送验证码");
        }
        if (Boolean.TRUE.equals(redisUtil.hasKey(CODE_LOCK_KEY + email))) {
            throw new main.index.meprojectone.expception.BizException("验证码发送过于频繁，请稍后再试");
        }

        String code = VerificationCode();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(myEmail);
        message.setTo(email);
        message.setSubject("智能健康管理系统——邮箱验证码");
        message.setText("您的验证码是 " + code + " ，有效期 5 分钟。如非本人操作请忽略本邮件。");

        try {
            mailSender.send(message);
        } catch (Exception e) {
            // 邮件配置错误时不写入验证码，避免前端拿到“发送成功”却收不到邮件
            log.error("验证码邮件发送失败: {}", e.getMessage());
            throw new main.index.meprojectone.expception.BizException("验证码发送失败，请检查邮箱配置或稍后重试");
        }

        redisUtil.set(email, code, 5L, TimeUnit.MINUTES);
        redisUtil.set(CODE_LOCK_KEY + email, "1", 60L, TimeUnit.SECONDS);
    }
}
