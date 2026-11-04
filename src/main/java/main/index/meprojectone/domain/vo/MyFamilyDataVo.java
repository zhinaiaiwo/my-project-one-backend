package main.index.meprojectone.domain.vo;

import lombok.Builder;
import lombok.Data;
import main.index.meprojectone.enums.FamilyUserType;

@Data
@Builder
public class MyFamilyDataVo {

//    familyname: '勇敢牛牛',
//    familytype: 2,
//    familyUserlenth: 2

    private Long familyId;
    private String familyName;
    private FamilyUserType familyType;
    private Long familyUserLength;
}
