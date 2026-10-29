package main.index.meprojectone.domain.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterDto {

    @NotNull(message = "邮箱不能为空")
    private String email;
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{8,16}$", message = "密码必须为8~16位，且同时包含字母和数字")
    @NotNull(message = "密码不能为空")
    private String password;
    @NotNull(message = "验证码不能为空")
    private String VerificationCode;

    private String userType;

    private String InvitationCode;  // 管理员注册时的邀请码

    @NotNull(message = "姓名不能为空")
    private String username;

}
