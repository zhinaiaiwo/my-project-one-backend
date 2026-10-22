package main.index.meprojectone.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 家庭组表
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("family_group")
@ApiModel(value="FamilyGroup对象", description="家庭组表")
public class FamilyGroup implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "【页面】家庭名称（familyname，页面顶部“XX 欢迎你”）")
    @TableField("family_name")
    private String familyName;

    @ApiModelProperty(value = "【页面】创建人（familyDatails.CreateUser / 成员类型 0）")
    @TableField("creator_id")
    private Long creatorId;

    @ApiModelProperty(value = "【页面】8 位家庭邀请码（InvitationCode，加入家庭时输入）")
    @TableField("invite_code")
    private String inviteCode;


}
