package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.Admin.SendMsgDto;
import main.index.meprojectone.domain.vo.Admin.AdminMsgVo;
import main.index.meprojectone.domain.vo.MsgVo;
import main.index.meprojectone.domain.vo.MsgListVo;
import main.index.meprojectone.service.IHealthSuggestionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 健康建议表（管理员 → 用户） 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Slf4j
@RestController
@RequestMapping("/health-suggestion")
@RequiredArgsConstructor
public class HealthSuggestionController {

    private final IHealthSuggestionService iHealthSuggestionService;

    @GetMapping("/getMsgList")
    public Result<List<MsgListVo>> getMsgLists(@RequestParam("userId") Long userId, @RequestParam("adminId") Long adminId) {
        log.info("userId = {}, adminId = {}", userId, adminId);
        return iHealthSuggestionService.getListMsg(userId, adminId);
    }

    @GetMapping("/getMsgListAll")
    public Result<List<MsgVo>> getMsgListAll(@RequestParam("userId") Long userId) {
        return iHealthSuggestionService.getMsgList(userId);
    }

    @GetMapping("/getMsgById")
    public Result<MsgVo> getMsg(@RequestParam("id") Long id) {
        return iHealthSuggestionService.getMsgById(id);
    }

    @PutMapping("/sendMessage")
    public Result<String> sendMessage(@RequestParam("adminId") Long adminId, @RequestBody SendMsgDto sendMsgDto) {
        return iHealthSuggestionService.sendMsg(adminId, sendMsgDto);
    }

    @GetMapping("/getListSendMsg")
    public Result<List<AdminMsgVo>> getListMsg(@RequestParam("adminId") Long adminId) {
        return iHealthSuggestionService.getMsgAll(adminId);
    }
}
