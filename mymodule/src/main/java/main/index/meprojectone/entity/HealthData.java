package main.index.meprojectone.entity;

import java.math.BigDecimal;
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
 * 健康数据表
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("health_data")
@ApiModel(value="HealthData对象", description="健康数据表")
public class HealthData implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "【页面】被记录人用户 ID（表单“姓名”选中的家庭成员）")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "【页面】来源/录入人（前端 Source = 当前登录用户 ID）")
    @TableField("recorder_id")
    private Long recorderId;

    @ApiModelProperty(value = "【页面】记录时间（RecordTime、列表“记录时间”、趋势图横轴）")
    @TableField("record_time")
    private LocalDateTime recordTime;

    @ApiModelProperty(value = "【页面】身高 m（Height）")
    @TableField("height")
    private BigDecimal height;

    @ApiModelProperty(value = "【页面】体重 kg（Weight）")
    @TableField("weight")
    private BigDecimal weight;

    @ApiModelProperty(value = "【页面】BMI（前端 toFixed(2) 计算后提交）")
    @TableField("bmi")
    private BigDecimal bmi;

    @ApiModelProperty(value = "【页面】舒张压 mmHg（DiastolicPressure）")
    @TableField("diastolic_pressure")
    private Integer diastolicPressure;

    @ApiModelProperty(value = "【页面】收缩压 mmHg（SystolicBloodPressure）")
    @TableField("systolic_pressure")
    private Integer systolicPressure;

    @ApiModelProperty(value = "【页面】血糖 mmol/L（BloodSugar）")
    @TableField("blood_sugar")
    private BigDecimal bloodSugar;

    @ApiModelProperty(value = "【页面】心率 次/分（HeartRate）")
    @TableField("heart_rate")
    private Integer heartRate;

    @ApiModelProperty(value = "【页面】血氧饱和度 %（BloodOxygen）")
    @TableField("blood_oxygen")
    private BigDecimal bloodOxygen;

    @ApiModelProperty(value = "【页面】睡眠时长 小时（sleepTime）")
    @TableField("sleep_time")
    private BigDecimal sleepTime;

    @ApiModelProperty(value = "【页面】睡眠质量：Excellent / Good / Poor（sleepQuality）")
    @TableField("sleep_quality")
    private String sleepQuality;

    @ApiModelProperty(value = "【页面】症状多选（symptoms），JSON 数组，如 ["headache","fatigue"]；无则 ["None"]")
    @TableField("symptoms")
    private String symptoms;

    @ApiModelProperty(value = "【页面】是否服药（isMedicationTaken）")
    @TableField("is_medication_taken")
    private Boolean isMedicationTaken;

    @ApiModelProperty(value = "【页面】是否空腹测量（isFasting）")
    @TableField("is_fasting")
    private Boolean isFasting;

    @ApiModelProperty(value = "【页面】备注（Remark）")
    @TableField("remark")
    private String remark;

    @ApiModelProperty(value = "【页面】最后更新用户（列表 updateUser）")
    @TableField("update_by")
    private Long updateBy;

    @ApiModelProperty(value = "【页面】最后修改时间（列表 updateTime）")
    @TableField("update_time")
    private LocalDateTime updateTime;

    @ApiModelProperty(value = "【技术】逻辑删除：0 未删除 / 1 已删除（列表“删除”按钮）")
    @TableField("deleted")
    private Integer deleted;


}
