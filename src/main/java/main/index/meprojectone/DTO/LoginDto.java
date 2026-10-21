package main.index.meprojectone.DTO;

import lombok.Data;

@Data
public class LoginDto {
    private String email;
    private String password;
    private String LoginType;
    private String VerificationCode;
}
