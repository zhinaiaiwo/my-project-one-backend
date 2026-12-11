package main.index.meprojectone.domain.vo.Admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import main.index.meprojectone.enums.InviteCodeStatus;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "邀请吗 返回VO")
public class InviteAdminVo {

    @Schema(description = "【页面】8 位管理员邀请码（管理员注册页 InvitationCode）")
    private String inviteCode;

    @Schema(description = "【技术】邀请人（当前管理员）用户 ID")
    private Long inviterId;

    @Schema(description = "【页面】被邀请人用户 ID，注册成功后回填")
    private Long inviteeId;
    private String inviteeName;

    @Schema(description = "【页面】状态：-1 待使用 / 0 已过期 / 1 已使用（页面 InvitationCodeStatus）")
    private InviteCodeStatus status;

    @Schema(description = "【页面】过期时间（表格“过期时间”列）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    @Schema(description = "【页面】使用时间（表格“使用时间”列）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime usedTime;

    @Schema(description = "【页面】创建时间（表格“创建时间”列）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;


}
