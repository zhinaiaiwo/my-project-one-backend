package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.vo.MsgVo;
import main.index.meprojectone.service.IHealthSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 健康总结报告表 前端控制器， AI生成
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
        return iHealthSummaryService.getMsgList(userId);
    }

    @GetMapping("/getAIMsgDetails")
    public Result<MsgVo> getAIMsgDetails(@RequestParam("msgId") Long msgId) {
        return iHealthSummaryService.getMsgDetails(msgId);
    }

}
