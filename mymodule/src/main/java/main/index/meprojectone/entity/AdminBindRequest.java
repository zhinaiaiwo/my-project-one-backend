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
 * 管理员绑定申请表
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("admin_bind_request")
@ApiModel(value="AdminBindRequest对象", description="管理员绑定申请表")
public class AdminBindRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "【页面】申请用户 ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "【页面】目标健康管理员用户 ID")
    @TableField("admin_id")
    private Long adminId;

    @ApiModelProperty(value = "【页面】状态：-1 待审批 / 0 已拒绝 / 1 已同意 / 2 已解除")
    @TableField("status")
    private Integer status;

    @ApiModelProperty(value = "【页面】申请时间")
    @TableField("apply_time")
    private LocalDateTime applyTime;

    @ApiModelProperty(value = "【页面】审批时间")
    @TableField("audit_time")
    private LocalDateTime auditTime;


}
