package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.HealthDataDto;
import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.domain.vo.HealthDataTabelVo;
import main.index.meprojectone.domain.vo.HealthDataVo;

import java.util.List;

/**
 * <p>
 * 健康数据表 服务类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface IHealthDataService extends IService<HealthData> {

    Result<String> inset(HealthDataDto healthDataDto, Long operatorId);

    Result<String> updateInformation(HealthDataDto healthDataDto, Long operatorId);

    Result<List<HealthDataVo>> getHealthDatas(Long userId);

    Result<List<HealthDataTabelVo>> getHealthDataMonthList(Long userId);

    Result<String> deleteInformationById(Long informationId, Long operatorId);
}
