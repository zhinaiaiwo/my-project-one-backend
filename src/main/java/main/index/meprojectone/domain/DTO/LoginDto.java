package main.index.meprojectone.domain.DTO;


import lombok.Data;

@Data
public class LoginDto {

    private String email;
    private String password;
    private String userType;
    private String loginType;
    private String verificationCode;

}
