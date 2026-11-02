package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.FamilyMember;
import main.index.meprojectone.Mapper.FamilyMemberMapper;
import main.index.meprojectone.domain.vo.FamilyUserVo;
import main.index.meprojectone.service.IFamilyMemberService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 家庭成员表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
public class FamilyMemberServiceImpl extends ServiceImpl<FamilyMemberMapper, FamilyMember> implements IFamilyMemberService {

    @Override
    public Result<FamilyUserVo> getFamilyUsers(Long userId) {
        // todo 还没写
        return null;
    }
}
