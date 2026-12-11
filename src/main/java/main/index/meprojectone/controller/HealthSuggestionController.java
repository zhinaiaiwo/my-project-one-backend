package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.common.AuthChecks;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.UserContext;
import main.index.meprojectone.domain.dto.Admin.SendMsgDto;
import main.index.meprojectone.domain.vo.Admin.AdminMsgVo;
import main.index.meprojectone.domain.vo.MsgListVo;
import main.index.meprojectone.domain.vo.MsgVo;
import main.index.meprojectone.interceptor.RequireAdmin;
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

    /** 用户查看某个管理员发来的建议列表。 */
    @GetMapping("/getMsgList")
    public Result<List<MsgListVo>> getMsgLists(@RequestParam("userId") Long userId,
                                               @RequestParam("adminId") Long adminId) {
        AuthChecks.requireSelf(userId);
        return iHealthSuggestionService.getListMsg(userId, adminId);
    }

    /** 用户查看全部建议。 */
    @GetMapping("/getMsgListAll")
    public Result<List<MsgVo>> getMsgListAll(@RequestParam("userId") Long userId) {
        AuthChecks.requireSelf(userId);
        return iHealthSuggestionService.getMsgList(userId);
    }

    /** 用户查看建议详情（同时标记为已读）。 */
    @GetMapping("/getMsgById")
    public Result<MsgVo> getMsg(@RequestParam("id") Long id) {
        return iHealthSuggestionService.getMsgById(id, UserContext.getUserId());
    }

    /** 管理员发送建议。 */
    @PutMapping("/sendMessage")
    @RequireAdmin
    public Result<String> sendMessage(@RequestParam("adminId") Long adminId,
                                      @RequestBody SendMsgDto sendMsgDto) {
        AuthChecks.requireSelf(adminId);
        return iHealthSuggestionService.sendMsg(adminId, sendMsgDto);
    }

    /** 管理员查看自己发送过的建议。 */
    @GetMapping("/getListSendMsg")
    @RequireAdmin
    public Result<List<AdminMsgVo>> getListMsg(@RequestParam("adminId") Long adminId) {
        AuthChecks.requireSelf(adminId);
        return iHealthSuggestionService.getMsgAll(adminId);
    }
}
