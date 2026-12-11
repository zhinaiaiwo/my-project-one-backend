package main.index.meprojectone.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import main.index.meprojectone.common.Emergency;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProFileDto {

    private Long id;
    private String name;
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String mail;
    private String gender;
    private Integer age;
    private String phone;
    @PastOrPresent(message = "出生日期不能晚于今天")
    private LocalDate dateOfBirth;
    private String avatar;
    /** 应急联系人；不传表示不修改，传空对象表示清空 */
    private Emergency emergency;

}
