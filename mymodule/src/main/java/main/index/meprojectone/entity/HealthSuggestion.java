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
@ApiModel(value="HealthSuggestion对象", description="健康建议表（管理员 → 用户）")
public class HealthSuggestion implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "【技术】发送人（当前健康管理员）用户 ID")
    @TableField("admin_id")
    private Long adminId;

    @ApiModelProperty(value = "【页面】接收用户（formData.userId / 列表“接收用户”）")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "【页面】标题（formData.title、列表“标题”）")
    @TableField("title")
    private String title;

    @ApiModelProperty(value = "【页面】内容 HTML（TipTap 输出 detail / details，前端 v-html 渲染）")
    @TableField("content")
    private String content;

    @ApiModelProperty(value = "【页面】是否已读：0 未读 / 1 已读（列表 status）")
    @TableField("is_read")
    private Integer isRead;

    @ApiModelProperty(value = "【页面】发送/接收时间（SendTime、receivedTime、列表“发送时间”）")
    @TableField("send_time")
    private LocalDateTime sendTime;


}
