package main.index.meprojectone.domain.DTO;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterDto {

    private String email;
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{8,16}$", message = "密码必须为8~16位，且同时包含字母和数字")
    private String password;
    private String ValidateCode;
    private String userType;
    private String InvitationCode;  // 管理员注册时的邀请码
    private String username;

}
