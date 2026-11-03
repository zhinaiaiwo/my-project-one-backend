package main.index.meprojectone.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import main.index.meprojectone.enums.InviteCodeStatus;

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
@Builder
@Schema(name="AdminInvite对象", description="管理员邀请码表")
public class AdminInvite implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "【页面】8 位管理员邀请码（管理员注册页 InvitationCode）")
    private String inviteCode;

    @Schema(description = "【技术】邀请人（当前管理员）用户 ID")
    private Long inviterId;

    @Schema(description = "【页面】被邀请人用户 ID，注册成功后回填")
    private Long inviteeId;

    @Schema(description = "【页面】状态：-1 待使用 / 0 已过期 / 1 已使用（页面 InvitationCodeStatus）")
    private InviteCodeStatus status;

    @Schema(description = "【页面】过期时间（表格“过期时间”列）")
    private LocalDateTime expireTime;

    @Schema(description = "【页面】使用时间（表格“使用时间”列）")
    private LocalDateTime usedTime;

    @Schema(description = "【页面】创建时间（表格“创建时间”列）")
    private LocalDateTime createTime;


}
