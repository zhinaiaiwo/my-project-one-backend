package main.index.meprojectone.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum BindStatus {
    WAITING(-1, "待审批"),
    DECLINED(0, "已拒绝"),
    AGREED(1, "已同意"),
    LIFTED(2, "已取消");
//    CANCEL(3, "已取消");

    @EnumValue
    private Integer value;
    private String desc;

    BindStatus(Integer code, String desc) {
        this.value = code;
        this.desc = desc;
    }

}
