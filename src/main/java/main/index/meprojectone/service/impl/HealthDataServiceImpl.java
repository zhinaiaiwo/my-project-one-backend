package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.HealthDataDto;
import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.Mapper.HealthDataMapper;
import main.index.meprojectone.domain.vo.HealthDataVo;
import main.index.meprojectone.service.IHealthDataService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 健康数据表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
public class HealthDataServiceImpl extends ServiceImpl<HealthDataMapper, HealthData> implements IHealthDataService {

    @Override
    public Result<List<HealthDataVo>> getHealthDatas(Long userId) {
        // todo 获取健康信息的，预计分页，但是前端还没写
        return null;
    }

    @Override
    public Result<String> inset(HealthDataDto healthDataDto) {

        HealthData healthData = HealthData.builder()
                .userId(healthDataDto.getUserId())
                .recorderId(healthDataDto.getRecorderId())
                .recordTime(LocalDateTime.now())
                .height(healthDataDto.getHeight())
                .weight(healthDataDto.getWeight())
                .bmi(healthDataDto.getBMI())
                .diastolicPressure(healthDataDto.getDiastolicPressure())
                .systolicPressure(healthDataDto.getSystolicBloodPressure())
                .bloodSugar(healthDataDto.getBloodSugar())
                .heartRate(healthDataDto.getHeartRate())
                .bloodOxygen(healthDataDto.getBloodOxygen())
                .sleepTime(healthDataDto.getSleepTime())
                .sleepQuality(healthDataDto.getSleepQuality())
                .symptoms(healthDataDto.getSymptoms())
                .isMedicationTaken(healthDataDto.getIsMedicationTaken())
                .isFasting(healthDataDto.getIsFasting())
                .remark(healthDataDto.getRemark())
                .updateBy(healthDataDto.getUpdateBy())
                .updateTime(LocalDateTime.now())
                .build();

        save(healthData);
        return Result.success();
    }
}
