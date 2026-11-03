package main.index.meprojectone.Utils;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class SendVerificationCodeUtil {


    @Value("${spring.mail.username}")
    private String myEmail;

//    @Autowired
    private final JavaMailSender mailSender;
    private final RedisUtil redisUtil;

    private static final SecureRandom RANDOM = new SecureRandom();
    // 大写字母 + 数字
    private static final String CHAR_POOL = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";


    public String verificationFamilyCode() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(CHAR_POOL.charAt(RANDOM.nextInt(CHAR_POOL.length())));
        }
        return sb.toString();
    }

    public String VerificationCode() {
        SecureRandom random = new SecureRandom();
        // 严格 6 位数
//        int num = random.nextInt(900000) + 100000;
        // 如果需要允许 0 开头：
        return String.format("%06d", random.nextInt(1_000_000));
    }

    public void SendVerificationCode(String email) {

        String code = VerificationCode();

        redisUtil.set(email, code, 5L, TimeUnit.MINUTES);

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(myEmail);
        message.setTo(email);
        message.setSubject("智能健康管理系统——邮箱验证码");
        message.setText("您的验证码是 " + code  + " , 有效期 5 分钟。如非本人操作请忽略本邮件。");

        mailSender.send(message);

    }
}
