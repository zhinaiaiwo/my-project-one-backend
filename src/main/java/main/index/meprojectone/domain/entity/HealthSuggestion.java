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
import main.index.meprojectone.enums.MessageStatus;

/**
 * <p>
 * 健康建议表（管理员 → 用户）
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("health_suggestion")
@Builder
@Schema(name="HealthSuggestion对象", description="健康建议表（管理员 → 用户）")
public class HealthSuggestion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "【技术】发送人（当前健康管理员）用户 ID")
    private Long adminId;

    @Schema(description = "【页面】接收用户（formData.userId / 列表“接收用户”）")
    private Long userId;

    @Schema(description = "【页面】标题（formData.title、列表“标题”）")
    private String title;

    @Schema(description = "【页面】内容 HTML（TipTap 输出 detail / details，前端 v-html 渲染）")
    private String content;

    @Schema(description = "【页面】是否已读：0 未读 / 1 已读（列表 status）")
    private MessageStatus isRead;

    @Schema(description = "【页面】发送/接收时间（SendTime、receivedTime、列表“发送时间”）")
    private LocalDateTime sendTime;


}
