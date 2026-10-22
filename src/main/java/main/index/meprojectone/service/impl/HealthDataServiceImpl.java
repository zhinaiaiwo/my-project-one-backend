package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.domain.entity.HealthData;
import main.index.meprojectone.Mapper.HealthDataMapper;
import main.index.meprojectone.service.IHealthDataService;
import org.springframework.stereotype.Service;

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

}
