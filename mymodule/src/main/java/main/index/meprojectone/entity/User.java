package main.index.meprojectone.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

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
@ApiModel(value="User对象", description="用户表（普通用户 / 健康管理员）")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "【页面】姓名：注册页、个人资料（只读）、管理员卡片")
    @TableField("username")
    private String username;

    @ApiModelProperty(value = "【技术】密码哈希：登录/注册/更改密码（建议 BCrypt，MD5 也可存）")
    @TableField("password")
    private String password;

    @ApiModelProperty(value = "【页面】邮箱，登录账号；个人资料、已绑定用户列表")
    @TableField("email")
    private String email;

    @ApiModelProperty(value = "【页面】手机号：个人资料、管理员卡片/详情、已绑定用户列表")
    @TableField("phone")
    private String phone;

    @ApiModelProperty(value = "【页面】头像/证件照地址：管理员卡片 admin.Avatar、管理员资料「证件照」上传；普通用户可空")
    @TableField("avatar")
    private String avatar;

    @ApiModelProperty(value = "【技术】角色：1 普通用户 / 2 健康管理员（/login 与 /admin-login）")
    @TableField("role")
    private Integer role;

    @ApiModelProperty(value = "【页面】性别：男 / 女（个人资料）")
    @TableField("gender")
    private String gender;

    @ApiModelProperty(value = "【页面】出生日期（个人资料 DateOfBirth）")
    @TableField("birth_date")
    private LocalDate birthDate;

    @ApiModelProperty(value = "【页面】年龄（个人资料自动计算后保存）")
    @TableField("age")
    private Integer age;

    @ApiModelProperty(value = "【页面】注册时间（个人资料 user.createTime）")
    @TableField("create_time")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "【页面】更新时间（个人资料 user.updateTime）")
    @TableField("update_time")
    private LocalDateTime updateTime;


}
