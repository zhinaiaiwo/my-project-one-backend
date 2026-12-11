package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.AuthChecks;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.vo.Admin.InviteAdminVo;
import main.index.meprojectone.interceptor.RequireAdmin;
import main.index.meprojectone.service.IAdminInviteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 管理员邀请码表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin-invite")
@RequireAdmin
public class AdminInviteController {

    private final IAdminInviteService iAdminInviteService;

    @GetMapping("/getAllCode")
    public Result<List<InviteAdminVo>> getAdminInvite(@RequestParam("adminId") Long adminId) {
        AuthChecks.requireSelf(adminId);
        return iAdminInviteService.getAdminInvite(adminId);
    }

    @PostMapping("/create-invite")
    public Result<String> createInvite(@RequestParam("adminId") Long adminId) {
        AuthChecks.requireSelf(adminId);
        return iAdminInviteService.createInvite(adminId);
    }

}
