package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.CreateFamilyDto;
import main.index.meprojectone.domain.entity.FamilyGroup;
import main.index.meprojectone.domain.vo.MyFamilyDataVo;

/**
 * <p>
 * 家庭组表 服务类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface IFamilyGroupService extends IService<FamilyGroup> {

    Result<MyFamilyDataVo> create(CreateFamilyDto createFamilyDto);

    Result<String> getNewInvitationCode(Long userId);

    Result<String> getOldInvitationCode(Long userId);

    Result<String> dissolveFamily(Long operatorId);
}
