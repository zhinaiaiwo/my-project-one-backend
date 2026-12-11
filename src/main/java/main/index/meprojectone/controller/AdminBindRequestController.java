package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.AuthChecks;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.UserContext;
import main.index.meprojectone.domain.dto.Admin.BindStatusConditionDto;
import main.index.meprojectone.domain.dto.Admin.GetUserSDto;
import main.index.meprojectone.domain.dto.AdminAuditDto;
import main.index.meprojectone.domain.dto.AdminBindIdDto;
import main.index.meprojectone.domain.vo.Admin.AdminBindUserVo;
import main.index.meprojectone.domain.vo.Admin.BindStatusVo;
import main.index.meprojectone.domain.vo.Admin.UserVo;
import main.index.meprojectone.domain.vo.AdminAndStatusVo;
import main.index.meprojectone.interceptor.RequireAdmin;
import main.index.meprojectone.service.IAdminBindRequestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 管理员绑定申请表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin-bind")
public class AdminBindRequestController {

    private final IAdminBindRequestService iAdminBindRequestService;

    /** 用户提交绑定申请。 */
    @PostMapping("/commitAdminId")
    public Result<String> commitAdminId(@RequestBody AdminBindIdDto adminBindIdDto) {
        AuthChecks.requireSelf(adminBindIdDto.getUserId());
        return iAdminBindRequestService.bind(adminBindIdDto);
    }

    /** 用户查询当前管理员及绑定状态。 */
    @GetMapping("/getAdminAndStatus")
    public Result<AdminAndStatusVo> getAdminAndStatus(@RequestParam("id") Long id) {
        AuthChecks.requireSelf(id);
        return iAdminBindRequestService.getAdminAndStatus(id);
    }

    /** 用户取消申请 / 解除绑定。 */
    @PostMapping("/cancelBindAdmin")
    public Result<String> cancelBindAdmin(@RequestParam Long userId) {
        AuthChecks.requireSelf(userId);
        return iAdminBindRequestService.cancelBindAdminStatus(userId);
    }

    /** 管理员审批申请。 */
    @PutMapping("/audit")
    @RequireAdmin
    public Result<String> auditBind(@RequestBody AdminAuditDto auditDto) {
        return iAdminBindRequestService.auditBind(auditDto, UserContext.getUserId());
    }

    /** 管理员查看申请列表。 */
    @PostMapping("/getBindUsers")
    @RequireAdmin
    public Result<List<BindStatusVo>> getUserBind(@RequestBody BindStatusConditionDto bindStatusConditionDto,
                                                  @RequestParam("adminId") Long adminId) {
        AuthChecks.requireSelf(adminId);
        return iAdminBindRequestService.getUserStatus(bindStatusConditionDto, adminId);
    }

    /** 管理员查看已绑定用户。 */
    @PostMapping("/getUserS")
    @RequireAdmin
    public Result<List<UserVo>> getUserS(@RequestBody GetUserSDto getUserSDto,
                                         @RequestParam("adminId") Long adminId) {
        AuthChecks.requireSelf(adminId);
        return iAdminBindRequestService.getUserS(getUserSDto, adminId);
    }

    /** 管理员查看已绑定用户的简要列表（用于发送建议）。 */
    @GetMapping("/getAdminBindUser")
    @RequireAdmin
    public Result<List<AdminBindUserVo>> getAdminBindUser(@RequestParam("adminId") Long adminId) {
        AuthChecks.requireSelf(adminId);
        return iAdminBindRequestService.getAdminBindUserIdAndUsername(adminId);
    }
}
