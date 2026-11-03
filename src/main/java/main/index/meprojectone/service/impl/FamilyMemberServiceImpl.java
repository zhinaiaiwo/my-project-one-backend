package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.FamilyMember;
import main.index.meprojectone.Mapper.FamilyMemberMapper;
import main.index.meprojectone.domain.vo.FamilyUserVo;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IFamilyMemberService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 家庭成员表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
@RequiredArgsConstructor
public class FamilyMemberServiceImpl extends ServiceImpl<FamilyMemberMapper, FamilyMember> implements IFamilyMemberService {

    private final UserMapper userMapper;

    @Override
    public Result<String> joinFamilyCode(String code) {
        // todo 根据填写的 邀请码 加入家庭
        // 实现方法：
        // 1. 家庭表里面查询 邀请码是哪个家庭的。
        // 2. 对比 Redis 内的邀请码，并获取生成邀请码的 UserId
        // 3. 上述对比成功添加进 家庭人员表 里

        return Result.success("加入家庭成功");
    }

    @Override
    public Result<List<FamilyUserVo>> getFamilyUsers(Long userId) {

        Long familyId;
        try {
            familyId = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getUserId, userId)).getFamilyId();
        } catch (Exception e) {
            throw new BizException("没有加入任何家庭");
        }

        List<FamilyMember> familyMembers = baseMapper.selectList(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getFamilyId, familyId));

        List<FamilyUserVo> familyUserVoList = familyMembers.stream().map(o -> {
            return FamilyUserVo.builder()
                    .id(o.getUserId())
                    .inviter(o.getInviterId())
                    .joinTime(o.getJoinTime())
                    .name(userMapper.selectById(o.getUserId()).getUsername())
                    .build();
        }).toList();


        return Result.success(familyUserVoList);
    }
}
