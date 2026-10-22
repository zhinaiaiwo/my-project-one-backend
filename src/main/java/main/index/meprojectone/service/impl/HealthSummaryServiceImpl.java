package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.domain.entity.HealthSummary;
import main.index.meprojectone.Mapper.HealthSummaryMapper;
import main.index.meprojectone.service.IHealthSummaryService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 健康总结报告表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
public class HealthSummaryServiceImpl extends ServiceImpl<HealthSummaryMapper, HealthSummary> implements IHealthSummaryService {

}
