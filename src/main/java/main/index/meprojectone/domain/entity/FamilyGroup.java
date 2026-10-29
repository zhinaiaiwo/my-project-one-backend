package main.index.meprojectone.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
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
@Builder
@TableName("family_group")
@Schema(name="FamilyGroup对象", description="家庭组表")
public class FamilyGroup implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "【页面】家庭名称（familyname，页面顶部“XX 欢迎你”）")
    private String familyName;

    @Schema(description = "【页面】创建人（familyDatails.CreateUser / 成员类型 0）")
    private Long creatorId;

    @Schema(description = "【页面】8 位家庭邀请码（InvitationCode，加入家庭时输入）")
    private String inviteCode;


}
