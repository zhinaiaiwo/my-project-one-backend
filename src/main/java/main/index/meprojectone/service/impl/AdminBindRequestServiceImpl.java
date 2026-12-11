package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.AdminBindRequestMapper;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.Admin.BindStatusConditionDto;
import main.index.meprojectone.domain.dto.Admin.GetUserSDto;
import main.index.meprojectone.domain.dto.AdminAuditDto;
import main.index.meprojectone.domain.dto.AdminBindIdDto;
import main.index.meprojectone.domain.entity.AdminBindRequest;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.Admin.AdminBindUserVo;
import main.index.meprojectone.domain.vo.Admin.BindStatusVo;
import main.index.meprojectone.domain.vo.Admin.UserVo;
import main.index.meprojectone.domain.vo.AdminAndStatusVo;
import main.index.meprojectone.enums.BindStatus;
import main.index.meprojectone.enums.UserType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IAdminBindRequestService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 管理员绑定申请表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
@RequiredArgsConstructor
public class AdminBindRequestServiceImpl extends ServiceImpl<AdminBindRequestMapper, AdminBindRequest>
        implements IAdminBindRequestService {

    private final UserMapper userMapper;

    @Override
    public Result<List<AdminBindUserVo>> getAdminBindUserIdAndUsername(Long adminId) {
        List<AdminBindUserVo> list = baseMapper.selectList(new LambdaQueryWrapper<AdminBindRequest>()
                        .eq(AdminBindRequest::getAdminId, adminId)
                        .eq(AdminBindRequest::getStatus, BindStatus.AGREED))
                .stream()
                .map(u -> {
                    User user = userMapper.selectById(u.getUserId());
                    return AdminBindUserVo.builder()
                            .id(u.getUserId())
                            .username(user == null ? "未知用户" : user.getUsername())
                            .email(user == null ? null : user.getEmail())
                            .build();
                })
                .toList();
        return Result.success(list);
    }

    @Override
    public Result<List<UserVo>> getUserS(GetUserSDto getUserSDto, Long adminId) {

        boolean hasCondition = getUserSDto != null
                && (StringUtils.hasText(getUserSDto.getUsername())
                || StringUtils.hasText(getUserSDto.getPhone())
                || StringUtils.hasText(getUserSDto.getEmail()));

        List<Long> userIds = List.of();
        if (hasCondition) {
            userIds = userMapper.selectList(new LambdaQueryWrapper<User>()
                            .like(StringUtils.hasText(getUserSDto.getUsername()), User::getUsername, getUserSDto.getUsername())
                            .eq(StringUtils.hasText(getUserSDto.getPhone()), User::getPhone, getUserSDto.getPhone())
                            .eq(StringUtils.hasText(getUserSDto.getEmail()), User::getEmail, getUserSDto.getEmail()))
                    .stream().map(User::getId).toList();
            if (userIds.isEmpty()) {
                return Result.success(List.of());
            }
        }

        List<AdminBindRequest> requests = baseMapper.selectList(new LambdaQueryWrapper<AdminBindRequest>()
                .eq(AdminBindRequest::getAdminId, adminId)
                .eq(AdminBindRequest::getStatus, BindStatus.AGREED)
                .in(hasCondition, AdminBindRequest::getUserId, userIds));

        List<UserVo> userVo = requests.stream().map(request -> {
            User user = userMapper.selectById(request.getUserId());
            return UserVo.builder()
                    .id(request.getId())
                    .userId(request.getUserId())
                    .username(user == null ? "未知用户" : user.getUsername())
                    .phone(user == null ? null : user.getPhone())
                    .email(user == null ? null : user.getEmail())
                    .bindTime(request.getAuditTime())
                    .build();
        }).toList();

        return Result.success(userVo);
    }

    @Override
    public Result<List<BindStatusVo>> getUserStatus(BindStatusConditionDto condition, Long adminId) {

        if (condition == null) {
            condition = new BindStatusConditionDto();
        }

        List<Long> userIds = List.of();
        if (StringUtils.hasText(condition.getUsername())) {
            userIds = userMapper.selectList(new LambdaQueryWrapper<User>()
                            .like(User::getUsername, condition.getUsername()))
                    .stream().map(User::getId).toList();
            if (userIds.isEmpty()) {
                return Result.success(List.of());
            }
        }

        List<AdminBindRequest> requestList = baseMapper.selectList(new LambdaQueryWrapper<AdminBindRequest>()
                .eq(AdminBindRequest::getAdminId, adminId)
                .eq(condition.getStatus() != null, AdminBindRequest::getStatus, condition.getStatus())
                .in(!userIds.isEmpty(), AdminBindRequest::getUserId, userIds)
                .orderByDesc(AdminBindRequest::getId));

        List<BindStatusVo> resultVo = requestList.stream().map(request -> {
            User user = userMapper.selectById(request.getUserId());
            return BindStatusVo.builder()
                    .id(request.getId())
                    .userId(request.getUserId())
                    .username(user == null ? "未知用户" : user.getUsername())
                    .status(request.getStatus())
                    .applyTime(request.getApplyTime())
                    .auditTime(request.getAuditTime())
                    .build();
        }).toList();

        return Result.success(resultVo);
    }

    @Override
    public Result<String> cancelBindAdminStatus(Long userId) {

        AdminBindRequest latest = getLatestRequest(userId);
        if (latest == null) {
            throw new BizException("您还没有提交过管理员申请");
        }
        if (latest.getStatus() != BindStatus.WAITING && latest.getStatus() != BindStatus.AGREED) {
            throw new BizException("当前状态无需取消");
        }

        baseMapper.update(null, new LambdaUpdateWrapper<AdminBindRequest>()
                .eq(AdminBindRequest::getId, latest.getId())
                .set(AdminBindRequest::getStatus, BindStatus.LIFTED));

        return Result.success(latest.getStatus() == BindStatus.AGREED ? "已解除绑定" : "已取消申请");
    }

    @Override
    public Result<AdminAndStatusVo> getAdminAndStatus(Long userId) {

        AdminBindRequest latest = getLatestRequest(userId);
        if (latest == null) {
            throw new BizException("您还未选择任何管理员");
        }

        User admin = userMapper.selectById(latest.getAdminId());
        if (admin == null) {
            throw new BizException("管理员不存在或已注销");
        }

        AdminAndStatusVo vo = AdminAndStatusVo.builder()
                .id(admin.getId())
                .name(admin.getUsername())
                .avatar(admin.getAvatar())
                .phone(admin.getPhone())
                .mail(admin.getEmail())
                .review(latest.getStatus())
                .build();
        return Result.success(vo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> bind(AdminBindIdDto adminBindIdDto) {

        if (adminBindIdDto.getAdminId() == null || adminBindIdDto.getUserId() == null) {
            throw new BizException("缺少管理员或用户信息");
        }
        if (Objects.equals(adminBindIdDto.getAdminId(), adminBindIdDto.getUserId())) {
            throw new BizException("不能把自己设为健康管理员");
        }

        User user = userMapper.selectById(adminBindIdDto.getUserId());
        User admin = userMapper.selectById(adminBindIdDto.getAdminId());
        if (user == null || user.getRole() != UserType.USER) {
            throw new BizException("申请用户不存在");
        }
        if (admin == null || admin.getRole() != UserType.ADMIN) {
            throw new BizException("目标健康管理员不存在");
        }

        boolean alreadyAgreed = baseMapper.exists(new LambdaQueryWrapper<AdminBindRequest>()
                .eq(AdminBindRequest::getUserId, user.getId())
                .eq(AdminBindRequest::getStatus, BindStatus.AGREED));
        if (alreadyAgreed) {
            throw new BizException("您已绑定健康管理员，请先解除绑定");
        }

        boolean waiting = baseMapper.exists(new LambdaQueryWrapper<AdminBindRequest>()
                .eq(AdminBindRequest::getUserId, user.getId())
                .eq(AdminBindRequest::getStatus, BindStatus.WAITING));
        if (waiting) {
            throw new BizException("您已有待审批的申请，请耐心等待");
        }

        AdminBindRequest bindRequest = AdminBindRequest.builder()
                .adminId(admin.getId())
                .userId(user.getId())
                .status(BindStatus.WAITING)
                .applyTime(LocalDateTime.now())
                .build();
        save(bindRequest);

        return Result.success("申请成功，请等待管理员审批");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> auditBind(AdminAuditDto auditDto, Long adminId) {

        if (auditDto == null || auditDto.getRequestId() == null || auditDto.getAgree() == null) {
            throw new BizException("缺少审批参数");
        }

        AdminBindRequest request = baseMapper.selectById(auditDto.getRequestId());
        if (request == null) {
            throw new BizException("申请记录不存在");
        }
        if (!Objects.equals(request.getAdminId(), adminId)) {
            throw new BizException("无权审批该申请");
        }
        if (request.getStatus() != BindStatus.WAITING) {
            throw new BizException("该申请已处理，请刷新后重试");
        }

        BindStatus target = auditDto.getAgree() ? BindStatus.AGREED : BindStatus.DECLINED;
        int rows = baseMapper.update(null, new LambdaUpdateWrapper<AdminBindRequest>()
                .eq(AdminBindRequest::getId, request.getId())
                .eq(AdminBindRequest::getStatus, BindStatus.WAITING)
                .set(AdminBindRequest::getStatus, target)
                .set(AdminBindRequest::getAuditTime, LocalDateTime.now()));
        if (rows != 1) {
            throw new BizException("该申请已处理，请刷新后重试");
        }

        if (target == BindStatus.AGREED) {
            // 一个用户同时只能绑定一个管理员：旧的已同意记录置为已解除
            baseMapper.update(null, new LambdaUpdateWrapper<AdminBindRequest>()
                    .eq(AdminBindRequest::getUserId, request.getUserId())
                    .eq(AdminBindRequest::getStatus, BindStatus.AGREED)
                    .ne(AdminBindRequest::getId, request.getId())
                    .set(AdminBindRequest::getStatus, BindStatus.LIFTED));
            // 其他管理员同时待审批的申请自动拒绝
            baseMapper.update(null, new LambdaUpdateWrapper<AdminBindRequest>()
                    .eq(AdminBindRequest::getUserId, request.getUserId())
                    .eq(AdminBindRequest::getStatus, BindStatus.WAITING)
                    .ne(AdminBindRequest::getId, request.getId())
                    .set(AdminBindRequest::getStatus, BindStatus.DECLINED)
                    .set(AdminBindRequest::getAuditTime, LocalDateTime.now()));
        }

        return Result.success(target == BindStatus.AGREED ? "已同意该申请" : "已拒绝该申请");
    }

    private AdminBindRequest getLatestRequest(Long userId) {
        return baseMapper.selectOne(new LambdaQueryWrapper<AdminBindRequest>()
                .eq(AdminBindRequest::getUserId, userId)
                .orderByDesc(AdminBindRequest::getId)
                .last("limit 1"));
    }
}
