package main.index.meprojectone.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum FamilyUserType {
    CREATOR(1, "创建者"),
    GUARDIAN(2, "监护人"),
    WARD(3,  "被监护人");

    @EnumValue
    private final Integer value;
    private final String  desc;

    FamilyUserType(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }


}
