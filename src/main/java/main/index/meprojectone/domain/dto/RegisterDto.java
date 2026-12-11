package main.index.meprojectone.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDto {

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{8,16}$", message = "密码必须为8~16位，且同时包含字母和数字")
    private String password;

    @NotBlank(message = "验证码不能为空")
    private String verificationCode;

    /** user / admin，大小写不敏感。 */
    private String userType;

    /** 管理员注册时的邀请码。 */
    private String invitationCode;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名不能超过 50 个字符")
    private String username;
}
