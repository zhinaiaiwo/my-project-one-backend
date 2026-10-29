package main.index.meprojectone.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import main.index.meprojectone.enums.userType;

/**
 * <p>
 * 用户表（普通用户 / 健康管理员）
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("user")
@Builder
@Schema(name="User对象", description="用户表（普通用户 / 健康管理员）")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "【页面】姓名：注册页、个人资料（只读）、管理员卡片")
    private String username;

    @Schema(description = "【技术】密码哈希：登录/注册/更改密码（建议 BCrypt，MD5 也可存）")
    private String password;

    @Schema(description = "【页面】邮箱，登录账号；个人资料、已绑定用户列表")
    private String email;

    @Schema(description = "【页面】手机号：个人资料、管理员卡片/详情、已绑定用户列表")
    private String phone;

    @Schema(description = "【页面】头像/证件照地址：管理员卡片 admin.Avatar、管理员资料「证件照」上传；普通用户可空")
    private String avatar;

    @Schema(description = "【技术】角色：1 普通用户 / 2 健康管理员（/login 与 /admin-login）")
    private userType role;

    @Schema(description = "【页面】性别：男 / 女（个人资料）")
    private String gender;

    @Schema(description = "【页面】出生日期（个人资料 DateOfBirth）")
    private LocalDate birthDate;

    @Schema(description = "【页面】年龄（个人资料自动计算后保存）")
    private Integer age;

    @Schema(description = "【页面】注册时间（个人资料 user.createTime）")
    private LocalDateTime createTime;

    @Schema(description = "【页面】更新时间（个人资料 user.updateTime）")
    private LocalDateTime updateTime;


}
