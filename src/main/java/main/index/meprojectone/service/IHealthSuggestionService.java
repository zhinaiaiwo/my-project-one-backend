package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.Admin.SendMsgDto;
import main.index.meprojectone.domain.entity.HealthSuggestion;
import main.index.meprojectone.domain.vo.Admin.AdminMsgVo;
import main.index.meprojectone.domain.vo.MsgListVo;
import main.index.meprojectone.domain.vo.MsgVo;

import java.util.List;

/**
 * <p>
 * 健康建议表（管理员 → 用户） 服务类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface IHealthSuggestionService extends IService<HealthSuggestion> {

    Result<List<MsgListVo>> getListMsg(Long userId, Long adminId);

    Result<List<MsgVo>> getMsgList(Long userId);

    Result<MsgVo> getMsgById(Long id, Long userId);

    Result<String> sendMsg(Long adminId, SendMsgDto sendMsgDto);

    Result<List<AdminMsgVo>> getMsgAll(Long adminId);
}
