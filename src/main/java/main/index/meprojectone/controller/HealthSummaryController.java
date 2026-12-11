package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.AuthChecks;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.UserContext;
import main.index.meprojectone.domain.vo.MsgVo;
import main.index.meprojectone.service.IHealthSummaryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 健康总结报告表 前端控制器， AI 生成
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@RestController
@RequestMapping("/health-summary")
@RequiredArgsConstructor
public class HealthSummaryController {

    private final IHealthSummaryService iHealthSummaryService;

    @GetMapping("/getAiMsgList")
    public Result<List<MsgVo>> getAiMsgList(@RequestParam("userId") Long userId) {
        AuthChecks.requireSelf(userId);
        return iHealthSummaryService.getMsgList(userId);
    }

    @GetMapping("/getAIMsgDetails")
    public Result<MsgVo> getAIMsgDetails(@RequestParam("msgId") Long msgId) {
        return iHealthSummaryService.getMsgDetails(msgId, UserContext.getUserId());
    }

    /**
     * 生成本月健康总结报告。
     * force=true 时即使本月已生成也会重新生成。
     */
    @PutMapping("/ai-summary")
    public Result<String> aiCreateSummary(@RequestParam("userId") Long userId,
                                          @RequestParam(value = "force", defaultValue = "false") boolean force) {
        AuthChecks.requireSelf(userId);
        return iHealthSummaryService.createNewSummary(userId, force);
    }
}
