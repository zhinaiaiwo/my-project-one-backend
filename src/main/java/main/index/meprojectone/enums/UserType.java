package main.index.meprojectone.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;
import main.index.meprojectone.expception.BizException;

@Getter
public enum UserType {

    USER(1, "user"),
    ADMIN(2, "admin");


    @EnumValue
    private final Integer value;
    private final String  desc;

    UserType(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static UserType fromDesc(String desc) {
        for (UserType t : values()) {
            if (t.desc.equals(desc)) {
                return t;
            }
        }
        throw new BizException("未知用户类型: " + desc);
    }
}
