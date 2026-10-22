package main.index.meprojectone.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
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
 * 管理员邀请码表
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("admin_invite")
@ApiModel(value="AdminInvite对象", description="管理员邀请码表")
public class AdminInvite implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "【页面】8 位管理员邀请码（管理员注册页 InvitationCode）")
    @TableField("invite_code")
    private String inviteCode;

    @ApiModelProperty(value = "【技术】邀请人（当前管理员）用户 ID")
    @TableField("inviter_id")
    private Long inviterId;

    @ApiModelProperty(value = "【页面】被邀请人用户 ID，注册成功后回填")
    @TableField("invitee_id")
    private Long inviteeId;

    @ApiModelProperty(value = "【页面】状态：-1 待使用 / 0 已过期 / 1 已使用（页面 InvitationCodeStatus）")
    @TableField("status")
    private Integer status;

    @ApiModelProperty(value = "【页面】过期时间（表格“过期时间”列）")
    @TableField("expire_time")
    private LocalDateTime expireTime;

    @ApiModelProperty(value = "【页面】使用时间（表格“使用时间”列）")
    @TableField("used_time")
    private LocalDateTime usedTime;

    @ApiModelProperty(value = "【页面】创建时间（表格“创建时间”列）")
    @TableField("create_time")
    private LocalDateTime createTime;


}
