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
import main.index.meprojectone.enums.familyUserType;

/**
 * <p>
 * 家庭成员表
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("family_member")
@Builder
@Schema(name="FamilyMember对象", description="家庭成员表")
public class FamilyMember implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "【技术】家庭组 ID（user.familyId）")
    private Long familyId;

    @Schema(description = "【页面】成员用户 ID（family[].name 关联）")
    private Long userId;

    @Schema(description = "【页面】成员类型：0 创建人 / 1 监护人 / 2 被监护人（family[].type）")
    private familyUserType memberType;

    @Schema(description = "【页面】邀请人用户 ID（family[].Inviter，创建人为 NULL）")
    private Long inviterId;

    @Schema(description = "【页面】加入时间（family[].JoinTime）")
    private LocalDateTime joinTime;


}
