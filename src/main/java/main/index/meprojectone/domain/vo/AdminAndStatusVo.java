package main.index.meprojectone.domain.vo;


import lombok.Builder;
import lombok.Data;
import main.index.meprojectone.enums.BindStatus;

@Data
@Builder
public class AdminAndStatusVo {
    private Long id;
    private String name;
    private String avatar;
    private String phone;
    private String mail;
    private BindStatus review;
}
