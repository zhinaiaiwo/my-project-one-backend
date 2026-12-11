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
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.FamilyUserTypeDto;
import main.index.meprojectone.domain.entity.FamilyGroup;
import main.index.meprojectone.domain.entity.FamilyMember;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.FamilyUserVo;
import main.index.meprojectone.domain.vo.MyFamilyDataVo;
import main.index.meprojectone.enums.FamilyUserType;
import main.index.meprojectone.enums.UserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IFamilyMemberService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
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
@Slf4j
@RequiredArgsConstructor
public class FamilyMemberServiceImpl extends ServiceImpl<FamilyMemberMapper, FamilyMember> implements IFamilyMemberService {

    private final UserMapper userMapper;
    private final FamilyGroupMapper familyGroupMapper;
    private final RedisUtil redisUtil;

    @Override
    public Result<String> updateUserType(FamilyUserTypeDto dto, Long operatorId) {

        if (dto == null || dto.getUserId() == null || !StringUtils.hasText(dto.getUserType())) {
            throw new BizException("缺少成员类型参数");
        }

        FamilyMember operator = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, operatorId));
        FamilyMember target = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, dto.getUserId()));

        if (operator == null) {
            throw new BizException("您还没有加入家庭");
        }
        if (target == null || !Objects.equals(target.getFamilyId(), operator.getFamilyId())) {
            throw new BizException("该成员不在您的家庭中");
        }
        if (target.getMemberType() == FamilyUserType.CREATOR) {
            throw new BizException("创建人的成员类型不能修改");
        }
        if (operator.getMemberType() == FamilyUserType.WARD) {
            throw new BizException("被监护人没有权限修改成员类型");
        }
        if (operator.getMemberType() == FamilyUserType.GUARDIAN
                && target.getMemberType() == FamilyUserType.GUARDIAN
                && !Objects.equals(operator.getUserId(), target.getUserId())) {
            throw new BizException("监护人不能修改其他监护人的类型");
        }

        FamilyUserType type;
        try {
            type = FamilyUserType.valueOf(dto.getUserType().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BizException("不支持的成员类型");
        }
        if (type == FamilyUserType.CREATOR) {
            throw new BizException("不能把成员设置为创建人");
        }
        if (type == target.getMemberType()) {
            return Result.success("成员类型未发生变化");
        }

        baseMapper.update(null, new LambdaUpdateWrapper<FamilyMember>()
                .eq(FamilyMember::getId, target.getId())
                .set(FamilyMember::getMemberType, type));

        return Result.success("更改成功");
    }

    @Override
    public Result<MyFamilyDataVo> getFamilyDatails(Long userId) {

        FamilyMember familyMember = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, userId));
        if (familyMember == null) {
            throw new BizException("您还没有加入家庭");
        }

        FamilyGroup familyGroup = familyGroupMapper.selectById(familyMember.getFamilyId());
        if (familyGroup == null) {
            throw new BizException("家庭不存在或已解散");
        }

        long familyLength = baseMapper.selectCount(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getFamilyId, familyMember.getFamilyId()));

        MyFamilyDataVo myFamilyDataVo = MyFamilyDataVo.builder()
                .familyId(familyGroup.getId())
                .familyName(familyGroup.getFamilyName())
                .familyType(familyMember.getMemberType())
                .familyUserLength(familyLength)
                .build();

        return Result.success(myFamilyDataVo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> joinFamilyCode(String code, Long userId) {

        if (!StringUtils.hasText(code)) {
            throw new BizException("请输入邀请码");
        }
        String inviteCode = code.trim().toUpperCase(Locale.ROOT);

        User user = userMapper.selectById(userId);
        if (user == null || user.getRole() != UserType.USER) {
            throw new BizException("用户不存在");
        }

        FamilyGroup familyGroup = familyGroupMapper.selectOne(new LambdaQueryWrapper<FamilyGroup>()
                .eq(FamilyGroup::getInviteCode, inviteCode));
        if (familyGroup == null) {
            throw new BizException("邀请码无效");
        }

        Object cached = redisUtil.get(String.valueOf(familyGroup.getId()));
        if (!(cached instanceof Map<?, ?> map) || map.isEmpty()) {
            throw new BizException("邀请码已失效，请让家人刷新邀请码");
        }
        if (!Objects.equals(familyGroup.getInviteCode(), map.get("inviteCode"))) {
            throw new BizException("邀请码已失效，请让家人刷新邀请码");
        }

        if (baseMapper.exists(new LambdaQueryWrapper<FamilyMember>().eq(FamilyMember::getUserId, userId))) {
            throw new BizException("您已经加入了一个家庭，不能重复加入");
        }

        Object inviter = map.get("inviteCodeUser");
        Long inviterId = inviter instanceof Number number ? number.longValue() : null;

        save(FamilyMember.builder()
                .familyId(familyGroup.getId())
                .userId(userId)
                .memberType(FamilyUserType.WARD)
                .inviterId(inviterId)
                .joinTime(LocalDateTime.now())
                .build());

        return Result.success("加入家庭成功");
    }

    @Override
    public Result<List<FamilyUserVo>> getFamilyUsers(Long userId) {

        FamilyMember member = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, userId));
        if (member == null) {
            throw new BizException("您还没有加入家庭");
        }

        List<FamilyMember> familyMembers = baseMapper.selectList(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getFamilyId, member.getFamilyId()));

        Map<Long, User> userMap = userMapper.selectBatchIds(
                        familyMembers.stream().map(FamilyMember::getUserId).toList())
                .stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));

        List<FamilyUserVo> familyUserVoList = familyMembers.stream().map(item -> {
            User user = userMap.get(item.getUserId());
            User inviter = item.getInviterId() == null ? null : userMap.get(item.getInviterId());
            return FamilyUserVo.builder()
                    .id(item.getUserId())
                    .inviter(item.getInviterId())
                    .inviterName(inviter == null ? null : inviter.getUsername())
                    .joinTime(item.getJoinTime())
                    .type(item.getMemberType())
                    .name(user == null ? "未知用户" : user.getUsername())
                    .build();
        }).toList();

        return Result.success(familyUserVoList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> quitFamily(Long userId) {

        FamilyMember member = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, userId));
        if (member == null) {
            throw new BizException("您还没有加入家庭");
        }

        if (member.getMemberType() == FamilyUserType.CREATOR) {
            long count = baseMapper.selectCount(new LambdaQueryWrapper<FamilyMember>()
                    .eq(FamilyMember::getFamilyId, member.getFamilyId()));
            if (count > 1) {
                throw new BizException("您是该家庭的创建人，请先移除其他成员或解散家庭");
            }
            baseMapper.deleteById(member.getId());
            familyGroupMapper.deleteById(member.getFamilyId());
            redisUtil.delete(String.valueOf(member.getFamilyId()));
            return Result.success("已解散并退出家庭");
        }

        baseMapper.deleteById(member.getId());
        return Result.success("已退出家庭");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> kickMember(Long operatorId, Long targetUserId) {

        if (targetUserId == null) {
            throw new BizException("缺少要移除的成员");
        }
        if (Objects.equals(operatorId, targetUserId)) {
            throw new BizException("不能移除自己，请使用退出家庭");
        }

        FamilyMember operator = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, operatorId));
        FamilyMember target = baseMapper.selectOne(new LambdaQueryWrapper<FamilyMember>()
                .eq(FamilyMember::getUserId, targetUserId));

        if (operator == null) {
            throw new BizException("您还没有加入家庭");
        }
        if (target == null || !Objects.equals(target.getFamilyId(), operator.getFamilyId())) {
            throw new BizException("该成员不在您的家庭中");
        }
        if (target.getMemberType() == FamilyUserType.CREATOR) {
            throw new BizException("不能移除家庭创建人");
        }
        if (operator.getMemberType() == FamilyUserType.WARD) {
            throw new BizException("被监护人没有权限移除成员");
        }
        if (operator.getMemberType() == FamilyUserType.GUARDIAN
                && target.getMemberType() == FamilyUserType.GUARDIAN) {
            throw new BizException("监护人不能移除其他监护人");
        }

        baseMapper.deleteById(target.getId());
        return Result.success("已移除该成员");
    }
}
