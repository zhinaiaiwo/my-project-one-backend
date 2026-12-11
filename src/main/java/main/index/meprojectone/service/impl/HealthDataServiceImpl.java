package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.HealthDataDto;
import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.Mapper.HealthDataMapper;
import main.index.meprojectone.domain.vo.HealthDataTabelVo;
import main.index.meprojectone.domain.vo.HealthDataVo;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IHealthDataService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 健康数据表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
@RequiredArgsConstructor
public class HealthDataServiceImpl extends ServiceImpl<HealthDataMapper, HealthData> implements IHealthDataService {

    private final UserMapper userMapper;

    @Override
    public Result<String> deleteInformationById(Long informationId) {
        try {
            baseMapper.deleteById(informationId);
            return Result.success("删除成功");
        } catch (Exception e) {
            throw new BizException("操作失败，请重试");
        }
    }

    @Override
    public Result<List<HealthDataTabelVo>> getHealthDataMonthList(Long userId) {

        Page<HealthData> page = Page.of(1, 7);
        Page<HealthData> healthDataPage = baseMapper.selectPage(page, new LambdaQueryWrapper<HealthData>().eq(HealthData::getUserId, userId).orderByDesc(HealthData::getId));

        List<HealthData> healthDataPageRecords = healthDataPage.getRecords();

        List<HealthDataTabelVo> healthDataTabelVos = healthDataPageRecords.stream().map(o -> {
            return HealthDataTabelVo.builder().BloodSugar(o.getBloodSugar()).DiastolicPressure(o.getDiastolicPressure()).recordData(o.getRecordTime() != null ? o.getRecordTime().format(DateTimeFormatter.ofPattern("MM-dd")) : null).sleepTime(o.getSleepTime()).SystolicBloodPressure(o.getSystolicPressure()).Weight(o.getWeight()).build();
        }).collect(Collectors.toList());

        Collections.reverse(healthDataTabelVos);
        return Result.success(healthDataTabelVos);
    }

    @Override
    public Result<List<HealthDataVo>> getHealthDatas(Long userId) {
        // todo 获取健康信息的，预计分页，但是前端还没写，后续需修改
        List<HealthData> healthDataS = baseMapper.selectList(new LambdaQueryWrapper<HealthData>().eq(HealthData::getUserId, userId).orderByDesc(HealthData::getId));

        List<HealthDataVo> healthDataList = healthDataS.stream().map(o -> {

            return HealthDataVo.builder().healthInformationId(o.getId()).username(userMapper.selectById(o.getUserId()).getUsername()).height(o.getHeight())
                    .weight(o.getWeight()).diastolicPressure(o.getDiastolicPressure()).systolicBloodPressure(o.getSystolicPressure()).bloodSugar(o.getBloodSugar())
                    .heartRate(o.getHeartRate()).bloodOxygen(o.getBloodOxygen()).bmi(o.getBmi()).sleepTime(o.getSleepTime()).sleepQuality(o.getSleepQuality())
                    .symptoms(o.getSymptoms()).isMedicationTaken(o.getIsMedicationTaken()).isFasting(o.getIsFasting()).source(o.getRecorderId()).remark(o.getRemark())
                    .recordTime(o.getRecordTime()).updateTime(o.getUpdateTime()).updateUser(o.getUpdateBy())
                    .sourceName(userMapper.selectById(o.getRecorderId()).getUsername()).updateUserName(userMapper.selectById(o.getUpdateBy()).getUsername()).build();
        }).collect(Collectors.toList());

        return Result.success(healthDataList);
    }

    @Override
    public Result<String> inset(HealthDataDto healthDataDto) {

        HealthData healthData = HealthData.builder().userId(healthDataDto.getUserId()).recorderId(healthDataDto.getRecorderId()).recordTime(LocalDateTime.now())
                .height(healthDataDto.getHeight()).weight(healthDataDto.getWeight()).bmi(healthDataDto.getBMI()).diastolicPressure(healthDataDto.getDiastolicPressure())
                .systolicPressure(healthDataDto.getSystolicBloodPressure()).bloodSugar(healthDataDto.getBloodSugar()).heartRate(healthDataDto.getHeartRate())
                .bloodOxygen(healthDataDto.getBloodOxygen()).sleepTime(healthDataDto.getSleepTime()).sleepQuality(healthDataDto.getSleepQuality())
                .symptoms(healthDataDto.getSymptoms()).isMedicationTaken(healthDataDto.getIsMedicationTaken()).isFasting(healthDataDto.getIsFasting()).remark(healthDataDto.getRemark())
                .updateBy(healthDataDto.getUpdateBy()).updateTime(LocalDateTime.now()).build();

        save(healthData);
        return Result.success();
    }
}
