package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.domain.entity.HealthSuggestion;
import main.index.meprojectone.Mapper.HealthSuggestionMapper;
import main.index.meprojectone.service.IHealthSuggestionService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 健康建议表（管理员 → 用户） 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
public class HealthSuggestionServiceImpl extends ServiceImpl<HealthSuggestionMapper, HealthSuggestion> implements IHealthSuggestionService {

}
