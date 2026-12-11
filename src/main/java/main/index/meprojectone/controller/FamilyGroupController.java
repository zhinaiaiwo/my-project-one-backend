package main.index.meprojectone.controller;


import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.AuthChecks;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.CreateFamilyDto;
import main.index.meprojectone.domain.vo.MyFamilyDataVo;
import main.index.meprojectone.service.IFamilyGroupService;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 家庭组表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@RestController
@RequestMapping("/family-group")
@RequiredArgsConstructor
public class FamilyGroupController {

    private final IFamilyGroupService iFamilyGroupService;

    @PutMapping("/create-family")
    public Result<MyFamilyDataVo> createFamily(@RequestBody CreateFamilyDto createFamilyDto) {
        AuthChecks.requireUser();
        AuthChecks.requireSelf(createFamilyDto.getCreateUser());
        return iFamilyGroupService.create(createFamilyDto);
    }

    @GetMapping("/getNewFamilyInvitationCode")
    public Result<String> getNewFamilyInvitationCode(@RequestParam("userId") Long userId) {
        AuthChecks.requireSelf(userId);
        return iFamilyGroupService.getNewInvitationCode(userId);
    }

    @GetMapping("/getFamilyInvitationCode")
    public Result<String> getFamilyInvitationCode(@RequestParam("userId") Long userId) {
        AuthChecks.requireSelf(userId);
        return iFamilyGroupService.getOldInvitationCode(userId);
    }

}
