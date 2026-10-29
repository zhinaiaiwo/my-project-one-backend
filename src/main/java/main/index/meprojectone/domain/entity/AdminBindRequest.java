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
import main.index.meprojectone.enums.BindStatus;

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
@Builder
@Schema(name="AdminBindRequest对象", description="管理员绑定申请表")
public class AdminBindRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "【页面】申请用户 ID")
    private Long userId;

    @Schema(description = "【页面】目标健康管理员用户 ID")
    private Long adminId;

    @Schema(description = "【页面】状态：-1 待审批 / 0 已拒绝 / 1 已同意 / 2 已解除")
    private BindStatus status;

    @Schema(description = "【页面】申请时间")
    private LocalDateTime applyTime;

    @Schema(description = "【页面】审批时间")
    private LocalDateTime auditTime;


}
