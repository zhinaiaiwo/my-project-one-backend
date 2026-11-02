package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.AdminBindIdDto;
import main.index.meprojectone.domain.entity.AdminBindRequest;
import main.index.meprojectone.Mapper.AdminBindRequestMapper;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.AdminAndStatusVo;
import main.index.meprojectone.enums.BindStatus;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IAdminBindRequestService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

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
