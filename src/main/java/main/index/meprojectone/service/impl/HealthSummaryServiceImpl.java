package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.HealthSummary;
import main.index.meprojectone.Mapper.HealthSummaryMapper;
import main.index.meprojectone.domain.vo.MsgListVo;
import main.index.meprojectone.domain.vo.MsgVo;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IHealthSummaryService;
import org.springframework.stereotype.Service;

import java.util.List;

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

    @Override
    public Result<MsgVo> getMsgDetails(Long msgId) {

        HealthSummary healthSummary = baseMapper.selectOne(new LambdaQueryWrapper<HealthSummary>().eq(HealthSummary::getId, msgId));

        if (healthSummary == null) {
            throw new BizException("查看信息不合法");
        }

        MsgVo msgVo = MsgVo.builder().id(healthSummary.getId()).data(healthSummary.getCreateTime()).title(healthSummary.getTitle()).details(healthSummary.getContent()).build();

        return Result.success(msgVo);
    }

    @Override
    public Result<List<MsgVo>> getMsgList(Long userId) {

        List<HealthSummary> healthSummaries = baseMapper.selectList(new LambdaQueryWrapper<HealthSummary>().eq(HealthSummary::getUserId, userId));

        List<MsgVo> msgVos = healthSummaries.stream().map(o -> {
            return MsgVo.builder()
                    .id(o.getId())
                    .data(o.getCreateTime())
                    .title(o.getTitle())
                    .details(o.getContent()).build();
        }).toList();


        return Result.success(msgVos);
    }
}
