package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.vo.FamilyUserVo;
import main.index.meprojectone.service.IFamilyMemberService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping("/getFamilyUsersByUserId")
    public Result<FamilyUserVo> getFamilyUsersByUserId(@RequestParam("userId") Long userId){
        return iFamilyMemberService.getFamilyUsers(userId);
    }

}
