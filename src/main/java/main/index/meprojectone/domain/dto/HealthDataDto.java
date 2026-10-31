package main.index.meprojectone.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HealthDataDto {
    // id   (被录入人的id)
    private Long userId;
    // 姓名
    private String username;
    // 身高     (m)
    private BigDecimal Height;
    // 体重     (kg)
    private BigDecimal Weight;
    // 舒张压   (高压   mmHg)
    private Integer DiastolicPressure;
    // 收缩压   （低压  mmHg）
    private Integer SystolicBloodPressure;
    // 血糖     (mmol/L)
    private BigDecimal BloodSugar;
    // 心率     (次/分)
    private Integer HeartRate;
    // 血样饱和度 (%)
    private BigDecimal BloodOxygen;
    // Bmi  BMI=体重(kg)÷身高(m)2  (kg/m2)
    private BigDecimal BMI;
    // 睡眠时长     (h)
    private BigDecimal sleepTime;
    // 睡眠质量     (单选，优、良、差)
    private String sleepQuality;
    // 状态快照（点选，比打字快）
    // 症状：['头晕', '心悸']
    private List<String> symptoms;
    // 是否服药（布尔）
    private Boolean isMedicationTaken;
    // 是否空腹测量
    private Boolean isFasting;
    // 来源  (系统自动补充)
    private Long recorderId;
    // 备注
    private String Remark;
    // 记录时间, 自动生成, 后端生成
    // RecordTime: new Date().toISOString(),
    private Long updateBy;
}
