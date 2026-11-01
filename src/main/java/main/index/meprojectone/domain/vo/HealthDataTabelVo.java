package main.index.meprojectone.domain.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class HealthDataTabelVo {

    private String recordData;
    private BigDecimal Weight;
    private Integer DiastolicPressure;
    private Integer SystolicBloodPressure;
    private BigDecimal BloodSugar;
    private BigDecimal sleepTime;

}
