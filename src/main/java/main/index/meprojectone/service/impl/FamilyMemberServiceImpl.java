package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.Mapper.FamilyGroupMapper;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.Utils.RedisUtil;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.FamilyUserTypeDto;
import main.index.meprojectone.domain.entity.FamilyGroup;
import main.index.meprojectone.domain.entity.FamilyMember;
import main.index.meprojectone.Mapper.FamilyMemberMapper;
import main.index.meprojectone.domain.vo.FamilyUserVo;
import main.index.meprojectone.domain.vo.MyFamilyDataVo;
import main.index.meprojectone.enums.FamilyUserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IFamilyMemberService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 家庭成员表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FamilyMemberServiceImpl extends ServiceImpl<FamilyMemberMapper, FamilyMember> implements IFamilyMemberService {

    private final UserMapper userMapper;
    private final FamilyGroupMapper familyGroupMapper;
    private final RedisUtil redisUtil;

    @Override
    public Result<String> updateUserType(FamilyUserTypeDto familyUserTypeDto) {

        FamilyMember familyMember = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getUserId, familyUserTypeDto.getUserId()));

        if (Objects.equals(familyMember.getMemberType(), familyUserTypeDto.getUserType())) {
            return Result.success();
        }

        baseMapper.update(new LambdaUpdateWrapper<FamilyMember>().eq(FamilyMember::getId, familyMember.getId()).set(FamilyMember::getMemberType, FamilyUserType.valueOf(familyUserTypeDto.getUserType())));

        return Result.success("更改成功");
    }

    @Override
    public Result<MyFamilyDataVo> getFamilyDatails(Long userId) {

        FamilyMember familyMember = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getUserId, userId));

        if (familyMember == null){
            throw new BizException("您还没有加入家庭");
        }

        long familyLength = ((Number) baseMapper.selectList(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getFamilyId, familyMember.getFamilyId())).size()).longValue();

        String familyName = familyGroupMapper.selectById(familyMember.getFamilyId()).getFamilyName();

        MyFamilyDataVo myFamilyDataVo = MyFamilyDataVo.builder().familyName(familyName).familyType(familyMember.getMemberType()).familyUserLength(familyLength).familyId(familyMember.getId()).build();

        return Result.success(myFamilyDataVo);
    }

    @Override
    public Result<String> joinFamilyCode(String code, Long userId) {
        // 实现方法：
        // 1. 家庭表里面查询 邀请码是哪个家庭的。
        // 2. 对比 Redis 内的邀请码，并获取生成邀请码的 UserId
        // 3. 上述对比成功添加进 家庭人员表 里面

        FamilyGroup familyGroup = familyGroupMapper.selectOne(new LambdaQueryWrapper<FamilyGroup>().eq(FamilyGroup::getInviteCode, code));

        Map<String, Object> map = (Map<String, Object>) redisUtil.get(String.valueOf(familyGroup.getId()));

        if (!(map.isEmpty()) &&  Objects.equals(familyGroup.getInviteCode(), map.get("inviteCode"))) {
            log.info("1");
            if (!(baseMapper.exists(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getUserId, userId)))) {
                log.info("2");
                try {
                    save(FamilyMember.builder().familyId(familyGroup.getId()).userId(userId).memberType(FamilyUserType.WARD).inviterId(((Number) map.get("inviteCodeUser")).longValue()).joinTime(LocalDateTime.now()).build());
                    return Result.success("加入家庭成功");
                } catch (Exception e) {
                    throw new BizException("加入家庭失败");
                }
            }else if (baseMapper.exists(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getUserId, userId))){
                throw new BizException("您只能加入一个家庭");
            }
        }

        throw new BizException("邀请码已失效");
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
                    .type(o.getMemberType())
                    .name(userMapper.selectById(o.getUserId()).getUsername())
                    .build();
        }).toList();


        return Result.success(familyUserVoList);
    }
}
