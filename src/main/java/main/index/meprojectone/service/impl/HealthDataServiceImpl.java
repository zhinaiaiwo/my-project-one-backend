package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.FamilyMemberMapper;
import main.index.meprojectone.Mapper.HealthDataMapper;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.HealthDataDto;
import main.index.meprojectone.domain.entity.FamilyMember;
import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.HealthDataTabelVo;
import main.index.meprojectone.domain.vo.HealthDataVo;
import main.index.meprojectone.enums.FamilyUserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IHealthDataService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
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
    private final FamilyMemberMapper familyMemberMapper;

    @Override
    public Result<String> deleteInformationById(Long informationId, Long operatorId) {

        HealthData healthData = baseMapper.selectById(informationId);
        if (healthData == null) {
            throw new BizException("记录不存在或已被删除");
        }
        if (!canAccess(operatorId, healthData.getUserId(), healthData.getRecorderId())) {
            throw new BizException("无权删除该条健康记录");
        }

        baseMapper.deleteById(informationId);
        return Result.success("删除成功");
    }

    @Override
    public Result<List<HealthDataTabelVo>> getHealthDataMonthList(Long userId) {

        List<HealthData> records = baseMapper.selectList(new LambdaQueryWrapper<HealthData>()
                .eq(HealthData::getUserId, userId)
                .orderByDesc(HealthData::getId)
                .last("limit 7"));

        List<HealthDataTabelVo> healthDataTabelVos = records.stream()
                .map(o -> HealthDataTabelVo.builder()
                        .BloodSugar(o.getBloodSugar())
                        .DiastolicPressure(o.getDiastolicPressure())
                        .recordData(o.getRecordTime() != null
                                ? o.getRecordTime().format(DateTimeFormatter.ofPattern("MM-dd"))
                                : null)
                        .sleepTime(o.getSleepTime())
                        .SystolicBloodPressure(o.getSystolicPressure())
                        .Weight(o.getWeight())
                        .build())
                .collect(Collectors.toList());

        Collections.reverse(healthDataTabelVos);
        return Result.success(healthDataTabelVos);
    }

    @Override
    public Result<List<HealthDataVo>> getHealthDatas(Long userId) {

        List<HealthData> healthDataList = baseMapper.selectList(new LambdaQueryWrapper<HealthData>()
                .eq(HealthData::getUserId, userId)
                .orderByDesc(HealthData::getId));

        Map<Long, String> nameMap = loadUserNames(healthDataList);
        List<HealthDataVo> result = healthDataList.stream().map(o -> {
            return HealthDataVo.builder()
                    .healthInformationId(o.getId())
                    .username(nameMap.getOrDefault(o.getUserId(), "未知用户"))
                    .height(o.getHeight())
                    .weight(o.getWeight())
                    .diastolicPressure(o.getDiastolicPressure())
                    .systolicBloodPressure(o.getSystolicPressure())
                    .bloodSugar(o.getBloodSugar())
                    .heartRate(o.getHeartRate())
                    .bloodOxygen(o.getBloodOxygen())
                    .bmi(o.getBmi())
                    .sleepTime(o.getSleepTime())
                    .sleepQuality(o.getSleepQuality())
                    .symptoms(o.getSymptoms())
                    .isMedicationTaken(o.getIsMedicationTaken())
                    .isFasting(o.getIsFasting())
                    .source(o.getRecorderId())
                    .sourceName(nameMap.getOrDefault(o.getRecorderId(), "未知用户"))
                    .remark(o.getRemark())
                    .recordTime(o.getRecordTime())
                    .updateTime(o.getUpdateTime())
                    .updateUser(o.getUpdateBy())
                    .updateUserName(o.getUpdateBy() == null
                            ? null : nameMap.getOrDefault(o.getUpdateBy(), "未知用户"))
                    .build();
        }).collect(Collectors.toList());

        return Result.success(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> inset(HealthDataDto healthDataDto, Long operatorId) {

        validate(healthDataDto);
        Long targetUserId = healthDataDto.getUserId() == null ? operatorId : healthDataDto.getUserId();

        User target = userMapper.selectById(targetUserId);
        if (target == null) {
            throw new BizException("被记录的用户不存在");
        }
        if (!canAccess(operatorId, targetUserId, operatorId)) {
            throw new BizException("无权为该用户录入健康数据");
        }

        HealthData healthData = HealthData.builder()
                .userId(targetUserId)
                .recorderId(operatorId)
                .recordTime(LocalDateTime.now())
                .height(healthDataDto.getHeight())
                .weight(healthDataDto.getWeight())
                .bmi(calculateBmi(healthDataDto))
                .diastolicPressure(healthDataDto.getDiastolicPressure())
                .systolicPressure(healthDataDto.getSystolicBloodPressure())
                .bloodSugar(healthDataDto.getBloodSugar())
                .heartRate(healthDataDto.getHeartRate())
                .bloodOxygen(healthDataDto.getBloodOxygen())
                .sleepTime(healthDataDto.getSleepTime())
                .sleepQuality(healthDataDto.getSleepQuality())
                .symptoms(normalizeSymptoms(healthDataDto.getSymptoms()))
                .isMedicationTaken(healthDataDto.getIsMedicationTaken())
                .isFasting(healthDataDto.getIsFasting())
                .remark(healthDataDto.getRemark())
                .updateBy(operatorId)
                .updateTime(LocalDateTime.now())
                .build();

        save(healthData);
        return Result.success("提交成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> updateInformation(HealthDataDto healthDataDto, Long operatorId) {

        if (healthDataDto.getId() == null) {
            throw new BizException("缺少要修改的记录 ID");
        }
        HealthData existing = baseMapper.selectById(healthDataDto.getId());
        if (existing == null) {
            throw new BizException("记录不存在或已被删除");
        }
        if (!canAccess(operatorId, existing.getUserId(), existing.getRecorderId())) {
            throw new BizException("无权修改该条健康记录");
        }
        validate(healthDataDto);

        baseMapper.updateById(HealthData.builder()
                .id(existing.getId())
                .userId(existing.getUserId())
                .height(healthDataDto.getHeight())
                .weight(healthDataDto.getWeight())
                .bmi(calculateBmi(healthDataDto))
                .diastolicPressure(healthDataDto.getDiastolicPressure())
                .systolicPressure(healthDataDto.getSystolicBloodPressure())
                .bloodSugar(healthDataDto.getBloodSugar())
                .heartRate(healthDataDto.getHeartRate())
                .bloodOxygen(healthDataDto.getBloodOxygen())
                .sleepTime(healthDataDto.getSleepTime())
                .sleepQuality(healthDataDto.getSleepQuality())
                .symptoms(normalizeSymptoms(healthDataDto.getSymptoms()))
                .isMedicationTaken(healthDataDto.getIsMedicationTaken())
                .isFasting(healthDataDto.getIsFasting())
                .remark(healthDataDto.getRemark())
                .updateBy(operatorId)
                .updateTime(LocalDateTime.now())
                .build());

        return Result.success("修改成功");
    }

    /** 当前登录人是否有权查看/修改某人的健康数据：本人、录入人、或同家庭监护人/创建人。 */
    private boolean canAccess(Long operatorId, Long targetUserId, Long recorderId) {
        if (operatorId == null) {
            return false;
        }
        if (Objects.equals(operatorId, targetUserId) || Objects.equals(operatorId, recorderId)) {
            return true;
        }
        return canGuard(operatorId, targetUserId);
    }

    private boolean canGuard(Long operatorId, Long targetUserId) {
        if (operatorId == null || targetUserId == null) {
            return false;
        }
        FamilyMember operator = familyMemberMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, operatorId));
        FamilyMember target = familyMemberMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, targetUserId));
        return operator != null && target != null
                && Objects.equals(operator.getFamilyId(), target.getFamilyId())
                && operator.getMemberType() != FamilyUserType.WARD;
    }

    private Map<Long, String> loadUserNames(List<HealthData> records) {
        Set<Long> ids = new HashSet<>();
        for (HealthData record : records) {
            if (record.getUserId() != null) {
                ids.add(record.getUserId());
            }
            if (record.getRecorderId() != null) {
                ids.add(record.getRecorderId());
            }
            if (record.getUpdateBy() != null) {
                ids.add(record.getUpdateBy());
            }
        }
        if (ids.isEmpty()) {
            return Map.of();
        }
        return userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(User::getId, User::getUsername, (a, b) -> a));
    }

    private BigDecimal calculateBmi(HealthDataDto dto) {
        if (dto.getHeight() == null || dto.getWeight() == null
                || dto.getHeight().compareTo(BigDecimal.ZERO) <= 0) {
            return dto.getBmi();
        }
        BigDecimal heightMeter = dto.getHeight().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return dto.getWeight()
                .divide(heightMeter.multiply(heightMeter), 2, RoundingMode.HALF_UP);
    }

    private List<String> normalizeSymptoms(List<String> symptoms) {
        if (symptoms == null || symptoms.isEmpty()) {
            return List.of("None");
        }
        return symptoms;
    }

    private void validate(HealthDataDto dto) {
        if (dto.getHeight() == null || dto.getWeight() == null
                || dto.getDiastolicPressure() == null || dto.getSystolicBloodPressure() == null
                || dto.getBloodSugar() == null || dto.getHeartRate() == null
                || dto.getBloodOxygen() == null || dto.getSleepTime() == null) {
            throw new BizException("请完整填写健康数据");
        }
        if (dto.getHeight().compareTo(BigDecimal.valueOf(50)) < 0
                || dto.getHeight().compareTo(BigDecimal.valueOf(250)) > 0) {
            throw new BizException("身高应在 50~250 cm 之间");
        }
        if (dto.getWeight().compareTo(BigDecimal.valueOf(2)) < 0
                || dto.getWeight().compareTo(BigDecimal.valueOf(300)) > 0) {
            throw new BizException("体重应在 2~300 kg 之间");
        }
        if (dto.getDiastolicPressure() < 30 || dto.getDiastolicPressure() > 200
                || dto.getSystolicBloodPressure() < 50 || dto.getSystolicBloodPressure() > 300) {
            throw new BizException("血压数值不在合理范围内");
        }
        if (dto.getBloodSugar().compareTo(BigDecimal.valueOf(0)) < 0
                || dto.getBloodSugar().compareTo(BigDecimal.valueOf(50)) > 0) {
            throw new BizException("血糖应在 0~50 mmol/L 之间");
        }
        if (dto.getHeartRate() < 20 || dto.getHeartRate() > 250) {
            throw new BizException("心率应在 20~250 次/分之间");
        }
        if (dto.getBloodOxygen().compareTo(BigDecimal.valueOf(50)) < 0
                || dto.getBloodOxygen().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BizException("血氧饱和度应在 50~100% 之间");
        }
        if (dto.getSleepTime().compareTo(BigDecimal.ZERO) < 0
                || dto.getSleepTime().compareTo(BigDecimal.valueOf(24)) > 0) {
            throw new BizException("睡眠时长应在 0~24 小时之间");
        }
    }
}
