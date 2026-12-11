package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.HealthSummary;
import main.index.meprojectone.domain.vo.MsgListVo;
import main.index.meprojectone.domain.vo.MsgVo;

import java.util.List;

/**
 * <p>
 * 健康总结报告表 服务类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface IHealthSummaryService extends IService<HealthSummary> {

    Result<List<MsgVo>> getMsgList(Long userId);

    Result<MsgVo> getMsgDetails(Long msgId);

    Result<String> createNewSummary(Long userId);
}
