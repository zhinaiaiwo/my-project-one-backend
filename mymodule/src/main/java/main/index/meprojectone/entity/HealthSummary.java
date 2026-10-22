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
@ApiModel(value="HealthSummary对象", description="健康总结报告表")
public class HealthSummary implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "【技术】报告所属用户 ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "【页面】报告标题（列表“报告列表”项）")
    @TableField("title")
    private String title;

    @ApiModelProperty(value = "【页面】报告正文 HTML（details，前端 v-html 渲染）")
    @TableField("content")
    private String content;

    @ApiModelProperty(value = "【页面】生成时间（列表中的 data）")
    @TableField("create_time")
    private LocalDateTime createTime;


}
