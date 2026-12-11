package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.Mapper.AdminInviteMapper;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.Utils.SendVerificationCodeUtil;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.AdminInvite;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.Admin.InviteAdminVo;
import main.index.meprojectone.enums.InviteCodeStatus;
import main.index.meprojectone.enums.UserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IAdminInviteService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * <p>
 * 管理员邀请码表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminInviteServiceImpl extends ServiceImpl<AdminInviteMapper, AdminInvite> implements IAdminInviteService {

    /** 每个管理员最多同时持有 10 个未使用邀请码 */
    private static final int MAX_PENDING = 10;

    private final SendVerificationCodeUtil sendVerificationCodeUtil;
    private final UserMapper userMapper;

    @Override
    public Result<String> createInvite(Long adminId) {

        User admin = userMapper.selectById(adminId);
        if (admin == null || admin.getRole() != UserType.ADMIN) {
            throw new BizException("只有健康管理员可以生成邀请码");
        }

        long pending = baseMapper.selectCount(new LambdaQueryWrapper<AdminInvite>()
                .eq(AdminInvite::getInviterId, adminId)
                .eq(AdminInvite::getStatus, InviteCodeStatus.PENDING)
                .gt(AdminInvite::getExpireTime, LocalDateTime.now()));
        if (pending >= MAX_PENDING) {
            throw new BizException("待使用的邀请码过多，请先使用或等待过期");
        }

        String code = sendVerificationCodeUtil.inviteCode();
        while (baseMapper.exists(new LambdaQueryWrapper<AdminInvite>().eq(AdminInvite::getInviteCode, code))) {
            code = sendVerificationCodeUtil.inviteCode();
        }

        save(AdminInvite.builder()
                .inviteCode(code)
                .inviterId(adminId)
                .status(InviteCodeStatus.PENDING)
                .expireTime(LocalDateTime.now().plusDays(7))
                .createTime(LocalDateTime.now())
                .build());

        return Result.success(code);
    }

    @Override
    public Result<List<InviteAdminVo>> getAdminInvite(Long adminId) {

        // 惰性把过期的待使用邀请码标记为已过期
        baseMapper.update(null, new LambdaUpdateWrapper<AdminInvite>()
                .eq(AdminInvite::getInviterId, adminId)
                .eq(AdminInvite::getStatus, InviteCodeStatus.PENDING)
                .lt(AdminInvite::getExpireTime, LocalDateTime.now())
                .set(AdminInvite::getStatus, InviteCodeStatus.EXPIRED));

        List<AdminInvite> adminInvites = baseMapper.selectList(new LambdaQueryWrapper<AdminInvite>()
                .eq(AdminInvite::getInviterId, adminId));

        List<InviteAdminVo> listVo = adminInvites.stream()
                .sorted(Comparator.comparingInt((AdminInvite a) -> statusOrder(a.getStatus()))
                        .thenComparing(AdminInvite::getId, Comparator.reverseOrder()))
                .map(a -> InviteAdminVo.builder()
                        .inviteCode(a.getInviteCode())
                        .inviterId(a.getInviterId())
                        .inviteeId(a.getInviteeId())
                        .inviteeName(resolveInviteeName(a.getInviteeId()))
                        .status(a.getStatus())
                        .expireTime(a.getExpireTime())
                        .usedTime(a.getUsedTime())
                        .createTime(a.getCreateTime())
                        .build())
                .toList();

        return Result.success(listVo);
    }

    private String resolveInviteeName(Long inviteeId) {
        if (inviteeId == null) {
            return null;
        }
        User invitee = userMapper.selectById(inviteeId);
        return invitee == null ? null : invitee.getUsername();
    }

    private static int statusOrder(InviteCodeStatus status) {
        if (status == null) {
            return 3;
        }
        return switch (status) {
            case PENDING -> 0;
            case ALREADY -> 1;
            case EXPIRED -> 2;
        };
    }
}
