package main.index.meprojectone.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 健康数据提交 / 修改参数。
 */
@Data
public class HealthDataDto {

    /** 修改时必填：health_data.id */
    private Long id;

    /** 被记录人的用户 ID */
    private Long userId;

    /** 姓名（只读展示，按 userId 解析） */
    private String username;

    /** 身高 cm */
    private BigDecimal height;

    /** 体重 kg */
    private BigDecimal weight;

    /** 舒张压 mmHg */
    private Integer diastolicPressure;

    /** 收缩压 mmHg */
    private Integer systolicBloodPressure;

    /** 血糖 mmol/L */
    private BigDecimal bloodSugar;

    /** 心率 次/分 */
    private Integer heartRate;

    /** 血氧饱和度 % */
    private BigDecimal bloodOxygen;

    /** BMI，未传时后端按身高体重计算 */
    private BigDecimal bmi;

    /** 睡眠时长 h */
    private BigDecimal sleepTime;

    /** 睡眠质量 Excellent / Good / Poor */
    private String sleepQuality;

    /** 症状，JSON 数组 */
    private List<String> symptoms;

    /** 是否服药 */
    private Boolean isMedicationTaken;

    /** 是否空腹测量 */
    private Boolean isFasting;

    /** 录入人（后端以当前登录用户为准） */
    private Long recorderId;

    /** 备注 */
    private String remark;

    /** 最后更新人（后端以当前登录用户为准） */
    private Long updateBy;
}
