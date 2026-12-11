package main.index.meprojectone.domain.dto;

import lombok.Data;

@Data
public class FamilyUserTypeDto {

    /** 要修改的成员用户 ID */
    private Long userId;
    /** GUARDIAN / WARD */
    private String userType;
}
