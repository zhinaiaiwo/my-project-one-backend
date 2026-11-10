package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.Utils.SendVerificationCodeUtil;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.AdminInvite;
import main.index.meprojectone.Mapper.AdminInviteMapper;
import main.index.meprojectone.domain.vo.Admin.InviteAdminVo;
import main.index.meprojectone.enums.InviteCodeStatus;
import main.index.meprojectone.service.IAdminInviteService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 管理员邀请码表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
@RequiredArgsConstructor
public class AdminInviteServiceImpl extends ServiceImpl<AdminInviteMapper, AdminInvite> implements IAdminInviteService {

    private final SendVerificationCodeUtil sendVerificationCodeUtil;
    private final UserMapper userMapper;

    @Override
    public Result<String> createInvite(Long adminId) {
        // todo 这里前端需要添加一个弹窗，和家庭邀请码一样的， 现在还没写

        String invited = sendVerificationCodeUtil.inviteCode();
        AdminInvite adminInvite = AdminInvite.builder().inviteCode(invited).inviterId(adminId).status(InviteCodeStatus.PENDING).expireTime(LocalDateTime.now().plusDays(7)).createTime(LocalDateTime.now()).build();

        save(adminInvite);

        return Result.success(invited);
    }

    @Override
    public Result<List<InviteAdminVo>> getAdminInvite(Long adminId) {

        // todo 分组有问题
        List<AdminInvite> adminInvites = baseMapper.selectList(new LambdaQueryWrapper<AdminInvite>().eq(AdminInvite::getInviterId, adminId)
                .orderByAsc(AdminInvite::getStatus)
                .orderByDesc(AdminInvite::getId));

        List<InviteAdminVo> listVo = List.of();

        if (! adminInvites.isEmpty()) {
            listVo = adminInvites.stream().map(a -> {
                return InviteAdminVo.builder().inviteCode(a.getInviteCode()).inviterId(a.getInviterId()).inviteeId(a.getInviteeId()).inviteeName(a.getInviteeId() == null ? null : userMapper.selectById(a.getInviteeId()).getUsername()).status(a.getStatus()).expireTime(a.getExpireTime()).usedTime(a.getUsedTime()).createTime(a.getCreateTime()).build();
            }).toList();
        }

        return Result.success(listVo);
    }
}
