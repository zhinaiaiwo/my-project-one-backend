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

/**
 * <p>
 * 健康总结报告表
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("health_summary")
@Builder
@Schema(name="HealthSummary对象", description="健康总结报告表")
public class HealthSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "【技术】报告所属用户 ID")
    private Long userId;

    @Schema(description = "【页面】报告标题（列表“报告列表”项）")
    private String title;

    @Schema(description = "【页面】报告正文 HTML（details，前端 v-html 渲染）")
    private String content;

    @Schema(description = "【页面】生成时间（列表中的 data）")
    private LocalDateTime createTime;


}
