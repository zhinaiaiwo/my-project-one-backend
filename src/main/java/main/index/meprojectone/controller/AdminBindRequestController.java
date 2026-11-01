package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.vo.AdminAndStatusVo;
import main.index.meprojectone.service.IAdminBindRequestService;
import org.springframework.web.bind.annotation.*;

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
    public Result<String> commitAdminId(@RequestBody Long id, Long userId){
        return iAdminBindRequestService.bind(id, userId);
    }

    @GetMapping("/getAdminAndStatus")
    public Result<AdminAndStatusVo> getAdminAndStatus(@RequestParam("id") Long id){
        return iAdminBindRequestService.getAdminAndStatus(id);
    }
}
