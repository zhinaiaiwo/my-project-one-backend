package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.Admin.BindStatusConditionDto;
import main.index.meprojectone.domain.dto.Admin.GetUserSDto;
import main.index.meprojectone.domain.dto.AdminBindIdDto;
import main.index.meprojectone.domain.entity.AdminBindRequest;
import main.index.meprojectone.Mapper.AdminBindRequestMapper;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.Admin.AdminBindUserVo;
import main.index.meprojectone.domain.vo.Admin.BindStatusVo;
import main.index.meprojectone.domain.vo.Admin.UserVo;
import main.index.meprojectone.domain.vo.AdminAndStatusVo;
import main.index.meprojectone.enums.BindStatus;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IAdminBindRequestService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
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
public class AdminBindRequestServiceImpl extends ServiceImpl<AdminBindRequestMapper, AdminBindRequest> implements IAdminBindRequestService {

    private final UserMapper userMapper;


    @Override
    public Result<List<AdminBindUserVo>> getAdminBindUserIdAndUsername(Long adminId) {

        List<AdminBindUserVo> list = baseMapper.selectList(new LambdaQueryWrapper<AdminBindRequest>().eq(AdminBindRequest::getAdminId, adminId).eq(AdminBindRequest::getStatus, BindStatus.AGREED)).stream().map(u -> {
            return AdminBindUserVo.builder()
                    .id(u.getUserId()).username(userMapper.selectById(u.getUserId()).getUsername()).email(userMapper.selectById(u.getUserId()).getEmail()).build();
        }).toList();

        return Result.success(list);
    }

    @Override
    public Result<List<UserVo>> getUserS(GetUserSDto getUserSDto, Long adminId) {

        List<Long> userIds = new ArrayList<>(List.of());
        userMapper.selectList(new LambdaQueryWrapper<User>().like(!Objects.equals(getUserSDto.getUsername(), ""), User::getUsername, getUserSDto.getUsername()).eq(!Objects.equals(getUserSDto.getEmail(), ""), User::getEmail, getUserSDto.getEmail()).eq(!Objects.equals(getUserSDto.getPhone(), ""), User::getPhone, getUserSDto.getPhone()))
                .forEach(user -> userIds.add(user.getId()));

//        if (userIds.isEmpty()){
//            userIds.add((long) -1);
//        }

        List<AdminBindRequest> adminBindRequests = baseMapper.selectList(new LambdaQueryWrapper<AdminBindRequest>().eq(AdminBindRequest::getAdminId, adminId).in(!userIds.isEmpty(), AdminBindRequest::getUserId, userIds).eq(AdminBindRequest::getStatus, BindStatus.AGREED));

        List<UserVo> userVo = List.of();
        if (!adminBindRequests.isEmpty()) {
            userVo = adminBindRequests.stream().map(u -> {
                User user = userMapper.selectById(u.getUserId());
                return UserVo.builder().id(u.getId()).userId(u.getUserId()).username(user.getUsername()).phone(user.getPhone()).email(user.getEmail()).bindTime(u.getAuditTime()).build();
            }).toList();
        }

        return Result.success(userVo);
    }

    @Override
    public Result<List<BindStatusVo>> getUserStatus(BindStatusConditionDto bindStatusConditionDto, Long adminId) {

        List<Long> userIds = new ArrayList<>(List.of());
        userMapper.selectList(new LambdaQueryWrapper<User>().like(User::getUsername, bindStatusConditionDto.getUsername())).forEach(i -> userIds.add(i.getId()));
//        if (userIds.isEmpty()){
//            userIds.add((long) -1);
//        }

        List<AdminBindRequest> userStatus = baseMapper.selectList(new LambdaQueryWrapper<AdminBindRequest>().eq(AdminBindRequest::getAdminId, adminId).eq(bindStatusConditionDto.getStatus() != null, AdminBindRequest::getStatus, bindStatusConditionDto.getStatus()).in(!userIds.isEmpty(), AdminBindRequest::getUserId, userIds)
                .orderByDesc(AdminBindRequest::getId));

        List<BindStatusVo> resultVo = List.of();
        
        if (!userStatus.isEmpty()){
            resultVo = userStatus.stream().map(o -> {
                return BindStatusVo.builder().id(o.getId()).userId(o.getUserId()).username(userMapper.selectById(o.getUserId()).getUsername()).status(o.getStatus()).applyTime(o.getApplyTime()).auditTime(o.getAuditTime()).build();
            }).toList();
        }

        return Result.success(resultVo);
    }

    @Override
    public Result<String> cancelBindAdminStatus(Long userId) {

        Page<AdminBindRequest> page = Page.of(1, 1);
        List<AdminBindRequest> adminBindRequests = baseMapper.selectPage(page, new LambdaQueryWrapper<AdminBindRequest>().eq(AdminBindRequest::getUserId, userId).orderByDesc(AdminBindRequest::getId)).getRecords();

        if (!(adminBindRequests.isEmpty())) {
            AdminBindRequest adminBindRequest = adminBindRequests.getFirst();

            int updated = baseMapper.update(new LambdaUpdateWrapper<AdminBindRequest>().eq(AdminBindRequest::getId, adminBindRequest.getId()).set(AdminBindRequest::getStatus, BindStatus.LIFTED));

            if (updated == 1 ){
                return Result.success("取消成功");
            }

        }

        throw new BizException("操作失败，请稍后重试");
    }

    @Override
    public Result<AdminAndStatusVo> getAdminAndStatus(Long id) {

        Page<AdminBindRequest> page = Page.of(1, 1);
        List<AdminBindRequest> adminBindRequests = baseMapper.selectPage(page, new LambdaQueryWrapper<AdminBindRequest>().eq(AdminBindRequest::getUserId, id).orderByDesc(AdminBindRequest::getId)).getRecords();

        if (!(adminBindRequests.isEmpty())) {
            AdminBindRequest adminBindRequest = adminBindRequests.getFirst();

            User admin = userMapper.selectById(adminBindRequest.getAdminId());

            AdminAndStatusVo adminAndStatusVo = AdminAndStatusVo.builder()
                    .id(adminBindRequest.getAdminId())
                    .name(admin.getUsername())
                    .avatar(admin.getAvatar())
                    .phone(admin.getPhone())
                    .mail(admin.getEmail())
                    .review(BindStatus.valueOf(String.valueOf(adminBindRequest.getStatus()))).build();

            return Result.success(adminAndStatusVo);
        }else {
            throw new BizException("您还未选着任何管理员");
        }
    }

    @Override
    public Result<String> bind(AdminBindIdDto adminBindIdDto) {
        // todo 用户Id后续存放在线程，后续修改，现临时借用数字，1
        try {
            AdminBindRequest bindRequest = AdminBindRequest.builder()
                    .adminId(adminBindIdDto.getAdminId())
                    .userId(adminBindIdDto.getUserId())
                    .status(BindStatus.WAITING)
                    .applyTime(LocalDateTime.now())
                    .build();

            save(bindRequest);
        } catch (Exception e) {
            throw new BizException("申请失败，请重试");
        }

        return Result.success("申请成功，请等待审批");
    }
}
