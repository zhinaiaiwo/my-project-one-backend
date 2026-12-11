package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.Mapper.FamilyGroupMapper;
import main.index.meprojectone.Mapper.FamilyMemberMapper;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.Utils.RedisUtil;
import main.index.meprojectone.Utils.SendVerificationCodeUtil;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.CreateFamilyDto;
import main.index.meprojectone.domain.entity.FamilyGroup;
import main.index.meprojectone.domain.entity.FamilyMember;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.MyFamilyDataVo;
import main.index.meprojectone.enums.FamilyUserType;
import main.index.meprojectone.enums.UserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IFamilyGroupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 家庭组表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FamilyGroupServiceImpl extends ServiceImpl<FamilyGroupMapper, FamilyGroup> implements IFamilyGroupService {

    private final SendVerificationCodeUtil sendVerificationCodeUtil;
    private final RedisUtil redisUtil;
    private final FamilyMemberMapper familyMemberMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<MyFamilyDataVo> create(CreateFamilyDto createFamilyDto) {

        if (createFamilyDto == null || createFamilyDto.getCreateUser() == null) {
            throw new BizException("缺少创建人信息");
        }
        String familyName = createFamilyDto.getName() == null ? "" : createFamilyDto.getName().trim();
        if (!StringUtils.hasText(familyName)) {
            throw new BizException("家庭名称不能为空");
        }
        if (familyName.length() > 50) {
            throw new BizException("家庭名称不能超过 50 个字符");
        }

        User creator = userMapper.selectById(createFamilyDto.getCreateUser());
        if (creator == null || creator.getRole() != UserType.USER) {
            throw new BizException("用户不存在");
        }
        if (familyMemberMapper.exists(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, creator.getId()))) {
            throw new BizException("您已经加入了一个家庭，不能重复创建");
        }

        String inviteCode = generateUniqueInviteCode();

        FamilyGroup familyGroup = FamilyGroup.builder()
                .creatorId(creator.getId())
                .familyName(familyName)
                .inviteCode(inviteCode)
                .build();
        save(familyGroup);

        familyMemberMapper.insert(FamilyMember.builder()
                .familyId(familyGroup.getId())
                .userId(creator.getId())
                .memberType(FamilyUserType.CREATOR)
                .inviterId(null)
                .joinTime(LocalDateTime.now())
                .build());

        cacheInviteCode(familyGroup, inviteCode, creator.getId());

        return Result.success(MyFamilyDataVo.builder()
                .familyId(familyGroup.getId())
                .familyName(familyName)
                .familyType(FamilyUserType.CREATOR)
                .familyUserLength(1L)
                .build());
    }

    @Override
    public Result<String> getNewInvitationCode(Long userId) {

        FamilyMember member = familyMemberMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, userId));
        if (member == null) {
            throw new BizException("您还没有加入家庭");
        }

        FamilyGroup familyGroup = baseMapper.selectById(member.getFamilyId());
        if (familyGroup == null) {
            throw new BizException("家庭不存在或已解散");
        }

        String inviteCode = generateUniqueInviteCode();
        baseMapper.update(null, new LambdaUpdateWrapper<FamilyGroup>()
                .eq(FamilyGroup::getId, familyGroup.getId())
                .set(FamilyGroup::getInviteCode, inviteCode));

        cacheInviteCode(familyGroup, inviteCode, userId);
        return Result.success(inviteCode);
    }

    @Override
    public Result<String> getOldInvitationCode(Long userId) {

        FamilyMember member = familyMemberMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, userId));
        if (member == null) {
            throw new BizException("您还没有加入家庭");
        }

        FamilyGroup familyGroup = baseMapper.selectById(member.getFamilyId());
        if (familyGroup == null) {
            throw new BizException("家庭不存在或已解散");
        }

        Object cached = redisUtil.get(String.valueOf(familyGroup.getId()));
        if (cached instanceof Map<?, ?> map && Objects.equals(map.get("inviteCode"), familyGroup.getInviteCode())) {
            return Result.success(familyGroup.getInviteCode());
        }
        // Redis 中不存在（过期或重启）时，让前端提示刷新邀请码
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> dissolveFamily(Long operatorId) {

        FamilyMember member = familyMemberMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, operatorId));
        if (member == null) {
            throw new BizException("您还没有加入家庭");
        }
        if (member.getMemberType() != FamilyUserType.CREATOR) {
            throw new BizException("只有创建人可以解散家庭");
        }

        List<FamilyMember> members = familyMemberMapper.selectList(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getFamilyId, member.getFamilyId()));
        if (members.size() > 1) {
            throw new BizException("家庭还有其他成员，请先移除成员");
        }

        familyMemberMapper.delete(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getFamilyId, member.getFamilyId()));
        baseMapper.deleteById(member.getFamilyId());
        redisUtil.delete(String.valueOf(member.getFamilyId()));

        return Result.success("家庭已解散");
    }

    private String generateUniqueInviteCode() {
        String code = sendVerificationCodeUtil.inviteCode();
        int guard = 0;
        while (baseMapper.exists(new LambdaQueryWrapper<FamilyGroup>().eq(FamilyGroup::getInviteCode, code))) {
            code = sendVerificationCodeUtil.inviteCode();
            if (++guard > 20) {
                throw new BizException("邀请码生成失败，请重试");
            }
        }
        return code;
    }

    private void cacheInviteCode(FamilyGroup familyGroup, String inviteCode, Long inviterId) {
        Map<String, Object> map = new HashMap<>();
        map.put("inviteCode", inviteCode);
        map.put("inviteCodeUser", inviterId);
        // 邀请码放 Redis 7 天，7 天内可重复使用
        redisUtil.set(String.valueOf(familyGroup.getId()), map, 7L, TimeUnit.DAYS);
    }
}
