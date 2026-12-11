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
    private final String desc;

    UserType(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    /**
     * 兼容前端传入 "user" / "USER" / "1" 等写法。
     */
    public static UserType fromDesc(String desc) {
        if (desc == null || desc.isBlank()) {
            return USER;
        }
        String normalized = desc.trim();
        for (UserType type : values()) {
            if (type.desc.equalsIgnoreCase(normalized)
                    || type.name().equalsIgnoreCase(normalized)
                    || String.valueOf(type.value).equals(normalized)) {
                return type;
            }
        }
        throw new BizException("未知用户类型: " + desc);
    }

    public static UserType fromValue(Integer value) {
        if (value != null) {
            for (UserType type : values()) {
                if (type.value.equals(value)) {
                    return type;
                }
            }
        }
        throw new BizException("未知用户角色: " + value);
    }
}
