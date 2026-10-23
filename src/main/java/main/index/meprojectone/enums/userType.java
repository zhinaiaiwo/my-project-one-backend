package main.index.meprojectone.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum userType {

    USER(1, "User"),
    ADMIN(2, "Admin");


    @EnumValue
    private final Integer value;
    private final String  desc;

    userType(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
