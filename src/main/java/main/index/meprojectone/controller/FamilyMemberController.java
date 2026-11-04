package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.FamilyUserTypeDto;
import main.index.meprojectone.domain.vo.FamilyUserVo;
import main.index.meprojectone.domain.vo.MyFamilyDataVo;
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

    @GetMapping("/getFamilyUsersByUserId")
    public Result<List<FamilyUserVo>> getFamilyUsersByUserId(@RequestParam("userId") Long userId){
        return iFamilyMemberService.getFamilyUsers(userId);
    }

    @PutMapping("/join-family-by-code")
    public Result<String> joinFamilyCode(@RequestParam("code") String code, @RequestParam("userId") Long userId) {
        return iFamilyMemberService.joinFamilyCode(code, userId);
    }

    @GetMapping("/getFamilyDataByUserId")
    public Result<MyFamilyDataVo> getFamilyDataByUserId(@RequestParam("userId") Long userId) {
        return iFamilyMemberService.getFamilyDatails(userId);
    }

    @PostMapping("/updateFamilyUserType")
    public Result<String> updateFamilyUserType(@RequestBody FamilyUserTypeDto familyUserTypeDto) {
        return iFamilyMemberService.updateUserType(familyUserTypeDto);
    }

    // todo 退出和踢出还没写

}
