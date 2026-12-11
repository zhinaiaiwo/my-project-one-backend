package main.index.meprojectone.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class HealthDataVo {

    private Long healthInformationId;
    // 姓名
    private String username;
    // 身高     (m)
    private BigDecimal height;
    // 体重     (kg)
    private BigDecimal weight;
    // 舒张压   (高压   mmHg)
    private Integer diastolicPressure;
    // 收缩压   （低压  mmHg）
    private Integer systolicBloodPressure;
    // 血糖     (mmol/L)
    private BigDecimal bloodSugar;
    // 心率     (次/分)
    private Integer heartRate;
    // 血样饱和度 (%)
    private BigDecimal bloodOxygen;
    // Bmi  BMI=体重(kg)÷身高(m)2  (kg/m2)
    private BigDecimal bmi;
    // 睡眠时长     (h)
    private BigDecimal sleepTime;
    // 睡眠质量     (单选，优、良、差)
    private String sleepQuality;

    // 状态快照（点选，比打字快）
    // 症状：['头晕', '心悸']
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> symptoms;
    // 是否服药（布尔）
    private Boolean isMedicationTaken;
    // 是否空腹测量
    private Boolean isFasting;


    // 来源  (系统自动补充)
    private Long source;
    private String sourceName;
    // 备注
    private String remark;
    // 记录时间, 自动生成
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recordTime;
    // 最后修改时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    // 最后更新用户
    private Long updateUser;
    private String updateUserName;
}
