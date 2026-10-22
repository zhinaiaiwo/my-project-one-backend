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
@ApiModel(value="UserEmergencyContact对象", description="应急联系人表（与用户一对一）")
public class UserEmergencyContact implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "【技术】所属用户 ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "【页面】应急联系人姓名（user.emergency.name）")
    @TableField("name")
    private String name;

    @ApiModelProperty(value = "【页面】关系：1 配偶 2 父亲 3 母亲 4 儿子 5 女儿 6 兄弟姐妹 7 朋友 8 其他")
    @TableField("relationship")
    private Integer relationship;

    @ApiModelProperty(value = "【页面】电话（user.emergency.phone）")
    @TableField("phone")
    private String phone;

    @ApiModelProperty(value = "【页面】邮箱（user.emergency.mail）")
    @TableField("email")
    private String email;


}
