package main.index.meprojectone.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;
import main.index.meprojectone.common.Emergency;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class ProFileVo {

    private Long id;
    private String name;
    private String mail;
    private String gender;
    private Integer age;
    private String phone;
    private LocalDate dateOfBirth;
    private String avatar;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    // 应急联系人
    private Emergency emergency;

}
