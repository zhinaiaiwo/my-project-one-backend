package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.Admin.BindStatusConditionDto;
import main.index.meprojectone.domain.dto.Admin.GetUserSDto;
import main.index.meprojectone.domain.dto.AdminAuditDto;
import main.index.meprojectone.domain.dto.AdminBindIdDto;
import main.index.meprojectone.domain.entity.AdminBindRequest;
import main.index.meprojectone.domain.vo.Admin.AdminBindUserVo;
import main.index.meprojectone.domain.vo.Admin.BindStatusVo;
import main.index.meprojectone.domain.vo.Admin.UserVo;
import main.index.meprojectone.domain.vo.AdminAndStatusVo;

import java.util.List;

/**
 * <p>
 * 管理员绑定申请表 服务类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface IAdminBindRequestService extends IService<AdminBindRequest> {

    Result<String> bind(AdminBindIdDto adminBindIdDto);

    Result<String> auditBind(AdminAuditDto auditDto, Long adminId);

    Result<AdminAndStatusVo> getAdminAndStatus(Long id);

    Result<String> cancelBindAdminStatus(Long userId);

    Result<List<BindStatusVo>> getUserStatus(BindStatusConditionDto bindStatusConditionDto, Long adminId);

    Result<List<UserVo>> getUserS(GetUserSDto getUserSDto, Long adminId);

    Result<List<AdminBindUserVo>> getAdminBindUserIdAndUsername(Long adminId);
}
