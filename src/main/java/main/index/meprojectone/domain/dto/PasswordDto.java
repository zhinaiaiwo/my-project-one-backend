package main.index.meprojectone.domain.dto;

import lombok.Data;

@Data
public class PasswordDto {

    private String oldPassword;
    private String newPassword;
    private String rePassword;


}
