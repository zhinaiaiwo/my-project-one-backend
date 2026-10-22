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
@ApiModel(value="FamilyMember对象", description="家庭成员表")
public class FamilyMember implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "【技术】家庭组 ID（user.familyId）")
    @TableField("family_id")
    private Long familyId;

    @ApiModelProperty(value = "【页面】成员用户 ID（family[].name 关联）")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "【页面】成员类型：0 创建人 / 1 监护人 / 2 被监护人（family[].type）")
    @TableField("member_type")
    private Integer memberType;

    @ApiModelProperty(value = "【页面】邀请人用户 ID（family[].Inviter，创建人为 NULL）")
    @TableField("inviter_id")
    private Long inviterId;

    @ApiModelProperty(value = "【页面】加入时间（family[].JoinTime）")
    @TableField("join_time")
    private LocalDateTime joinTime;


}
