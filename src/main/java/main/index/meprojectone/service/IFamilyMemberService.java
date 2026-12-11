package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.FamilyUserTypeDto;
import main.index.meprojectone.domain.entity.FamilyMember;
import main.index.meprojectone.domain.vo.FamilyUserVo;
import main.index.meprojectone.domain.vo.MyFamilyDataVo;

import java.util.List;

/**
 * <p>
 * 家庭成员表 服务类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface IFamilyMemberService extends IService<FamilyMember> {

    Result<List<FamilyUserVo>> getFamilyUsers(Long userId);

    Result<String> joinFamilyCode(String code, Long userId);

    Result<MyFamilyDataVo> getFamilyDatails(Long userId);

    Result<String> updateUserType(FamilyUserTypeDto familyUserTypeDto, Long operatorId);

    Result<String> quitFamily(Long userId);

    Result<String> kickMember(Long operatorId, Long targetUserId);
}
