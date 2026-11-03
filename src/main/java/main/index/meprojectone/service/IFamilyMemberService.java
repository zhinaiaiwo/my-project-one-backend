package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.FamilyMember;
import main.index.meprojectone.domain.vo.FamilyUserVo;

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

    Result<String> joinFamilyCode(String code);
}
