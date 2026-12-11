package main.index.meprojectone.enums;


import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum EmergencyContact {

    // 对应数据库注释：1 配偶 2 父亲 3 母亲 4 儿子 5 女儿 6 兄弟姐妹 7 朋友 8 其他
    SPOUSE(1, "配偶"),
    FATHER(2, "父亲"),
    MOTHER(3, "母亲"),
    SON(4, "儿子"),
    DAUGHTER(5, "女儿"),
    SIBLINGS(6, "兄弟姐妹"),
    FRIEND(7, "朋友"),
    OTHER(8, "其他");

    @EnumValue
    private final Integer value;
    private final String desc;

    EmergencyContact(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
