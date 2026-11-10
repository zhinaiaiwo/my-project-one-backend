package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.Admin.BindStatusConditionDto;
import main.index.meprojectone.domain.dto.Admin.GetUserSDto;
import main.index.meprojectone.domain.dto.AdminBindIdDto;
import main.index.meprojectone.domain.vo.Admin.AdminBindUserVo;
import main.index.meprojectone.domain.vo.Admin.BindStatusVo;
import main.index.meprojectone.domain.vo.Admin.UserVo;
import main.index.meprojectone.domain.vo.AdminAndStatusVo;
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

    @PostMapping("/commitAdminId")
    public Result<String> commitAdminId(@RequestBody AdminBindIdDto adminBindIdDto){
        return iAdminBindRequestService.bind(adminBindIdDto);
    }

    @GetMapping("/getAdminAndStatus")
    public Result<AdminAndStatusVo> getAdminAndStatus(@RequestParam("id") Long id){
        return iAdminBindRequestService.getAdminAndStatus(id);
    }

    @PostMapping("/cancelBindAdmin")
    public Result<String> cancelBindAdmin(@RequestParam Long userId) {
        return iAdminBindRequestService.cancelBindAdminStatus(userId);
//        return Result.success(String.valueOf(userId));
    }


    @PostMapping("/getBindUsers")
    public Result<List<BindStatusVo>> getUserBind(@RequestBody BindStatusConditionDto bindStatusConditionDto, @RequestParam("adminId") Long adminId){
        return iAdminBindRequestService.getUserStatus(bindStatusConditionDto, adminId);
    }


    @PostMapping("/getUserS")
    public Result<List<UserVo>> getUserS(@RequestBody GetUserSDto getUserSDto, @RequestParam("adminId") Long adminId) {
        return iAdminBindRequestService.getUserS(getUserSDto, adminId);
    }

    @GetMapping("/getAdminBindUser")
    public Result<List<AdminBindUserVo>> getAdminBindUser(@RequestParam("adminId") Long adminId) {
        return iAdminBindRequestService.getAdminBindUserIdAndUsername(adminId);
    }
}
