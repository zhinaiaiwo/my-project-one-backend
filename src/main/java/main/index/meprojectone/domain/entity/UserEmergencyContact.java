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
import main.index.meprojectone.enums.EmergencyContact;

/**
 * <p>
 * 应急联系人表（与用户一对一）
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("user_emergency_contact")
@Builder
@Schema(name="UserEmergencyContact对象", description="应急联系人表（与用户一对一）")
public class UserEmergencyContact implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "【技术】所属用户 ID")
    private Long userId;

    @Schema(description = "【页面】应急联系人姓名（user.emergency.name）")
    private String name;

    @Schema(description = "【页面】关系：1 配偶 2 父亲 3 母亲 4 儿子 5 女儿 6 兄弟姐妹 7 朋友 8 其他")
    private EmergencyContact relationship;

    @Schema(description = "【页面】电话（user.emergency.phone）")
    private String phone;

    @Schema(description = "【页面】邮箱（user.emergency.mail）")
    private String email;


}
