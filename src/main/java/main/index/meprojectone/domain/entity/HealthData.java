package main.index.meprojectone.domain.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.List;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * <p>
 * 健康数据表
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Builder
@NoArgsConstructor     // 解决下面的 List<String>的一些问题
@AllArgsConstructor    // 解决上面的那个注解导致的 @ Builder 注解出问题的问题
@TableName(value = "health_data", autoResultMap = true)
@Schema(name="HealthData对象", description="健康数据表")
public class HealthData implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "【页面】被记录人用户 ID（表单“姓名”选中的家庭成员）")
    private Long userId;

    @Schema(description = "【页面】来源/录入人（前端 Source = 当前登录用户 ID）")
    private Long recorderId;

    @Schema(description = "【页面】记录时间（RecordTime、列表“记录时间”、趋势图横轴）")
    private LocalDateTime recordTime;

    @Schema(description = "【页面】身高 m（Height）")
    private BigDecimal height;

    @Schema(description = "【页面】体重 kg（Weight）")
    private BigDecimal weight;

    @Schema(description = "【页面】BMI（前端 toFixed(2) 计算后提交）")
    private BigDecimal bmi;

    @Schema(description = "【页面】舒张压 mmHg（DiastolicPressure）")
    private Integer diastolicPressure;

    @Schema(description = "【页面】收缩压 mmHg（SystolicBloodPressure）")
    private Integer systolicPressure;

    @Schema(description = "【页面】血糖 mmol/L（BloodSugar）")
    private BigDecimal bloodSugar;

    @Schema(description = "【页面】心率 次/分（HeartRate）")
    private Integer heartRate;

    @Schema(description = "【页面】血氧饱和度 %（BloodOxygen）")
    private BigDecimal bloodOxygen;

    @Schema(description = "【页面】睡眠时长 小时（sleepTime）")
    private BigDecimal sleepTime;

    @Schema(description = "【页面】睡眠质量：Excellent / Good / Poor（sleepQuality）")
    private String sleepQuality;

    @Schema(description = "【页面】症状多选（symptoms），JSON 数组，如 ['headache','fatigue']；无则 ['None']")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> symptoms;

    @Schema(description = "【页面】是否服药（isMedicationTaken）")
    private Boolean isMedicationTaken;

    @Schema(description = "【页面】是否空腹测量（isFasting）")
    private Boolean isFasting;

    @Schema(description = "【页面】备注（Remark）")
    private String remark;

    @Schema(description = "【页面】最后更新用户（列表 updateUser）")
    private Long updateBy;

    @Schema(description = "【页面】最后修改时间（列表 updateTime）")
    private LocalDateTime updateTime;

    @Schema(description = "【技术】逻辑删除：0 未删除 / 1 已删除（列表“删除”按钮）")
    @TableLogic(value = "0", delval = "1")
    private Integer deleted;


}
