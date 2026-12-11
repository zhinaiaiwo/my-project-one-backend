package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.AuthChecks;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.UserContext;
import main.index.meprojectone.domain.dto.FamilyUserTypeDto;
import main.index.meprojectone.domain.vo.FamilyUserVo;
import main.index.meprojectone.domain.vo.MyFamilyDataVo;
import main.index.meprojectone.service.IFamilyGroupService;
import main.index.meprojectone.service.IFamilyMemberService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 家庭成员表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@RestController
@RequestMapping("/family")
@RequiredArgsConstructor
public class FamilyMemberController {

    private final IFamilyMemberService iFamilyMemberService;
    private final IFamilyGroupService iFamilyGroupService;

    @GetMapping("/getFamilyUsersByUserId")
    public Result<List<FamilyUserVo>> getFamilyUsersByUserId(@RequestParam("userId") Long userId) {
        AuthChecks.requireSelf(userId);
        return iFamilyMemberService.getFamilyUsers(userId);
    }

    @PutMapping("/join-family-by-code")
    public Result<String> joinFamilyCode(@RequestParam("code") String code,
                                         @RequestParam("userId") Long userId) {
        AuthChecks.requireSelf(userId);
        return iFamilyMemberService.joinFamilyCode(code, userId);
    }

    @GetMapping("/getFamilyDataByUserId")
    public Result<MyFamilyDataVo> getFamilyDataByUserId(@RequestParam("userId") Long userId) {
        AuthChecks.requireSelf(userId);
        return iFamilyMemberService.getFamilyDatails(userId);
    }

    /** 修改成员类型（创建人 / 监护人可操作，后端按当前登录人校验权限）。 */
    @PostMapping("/updateFamilyUserType")
    public Result<String> updateFamilyUserType(@RequestBody FamilyUserTypeDto familyUserTypeDto) {
        return iFamilyMemberService.updateUserType(familyUserTypeDto, UserContext.getUserId());
    }

    /** 主动退出家庭（创建人仅剩自己时会解散家庭）。 */
    @PostMapping("/quit")
    public Result<String> quitFamily(@RequestParam("userId") Long userId) {
        AuthChecks.requireSelf(userId);
        return iFamilyMemberService.quitFamily(userId);
    }

    /** 移除成员。 */
    @PostMapping("/kick")
    public Result<String> kickMember(@RequestParam("targetUserId") Long targetUserId) {
        return iFamilyMemberService.kickMember(UserContext.getUserId(), targetUserId);
    }

    /** 解散家庭（仅创建人，且家庭中只剩自己）。 */
    @PostMapping("/dissolve")
    public Result<String> dissolveFamily() {
        return iFamilyGroupService.dissolveFamily(UserContext.getUserId());
    }
}
