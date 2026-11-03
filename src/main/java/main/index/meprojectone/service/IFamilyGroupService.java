package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.CreateFamilyDto;
import main.index.meprojectone.domain.entity.FamilyGroup;

/**
 * <p>
 * 家庭组表 服务类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface IFamilyGroupService extends IService<FamilyGroup> {

    Result<String> create(CreateFamilyDto createFamilyDto);
}
