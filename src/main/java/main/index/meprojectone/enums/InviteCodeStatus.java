package main.index.meprojectone.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum InviteCodeStatus {
    PENDING(-1, "待使用"),
    EXPIRED(0, "已过期"),
    ALREADY(1, "已使用");

    @EnumValue
    private final Integer value;
    private final String  desc;

    InviteCodeStatus(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

}
