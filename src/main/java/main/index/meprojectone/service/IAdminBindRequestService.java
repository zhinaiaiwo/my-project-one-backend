package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.AdminBindIdDto;
import main.index.meprojectone.domain.entity.AdminBindRequest;
import main.index.meprojectone.domain.vo.AdminAndStatusVo;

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

    Result<AdminAndStatusVo> getAdminAndStatus(Long id);

    Result<String> cancelBindAdminStatus(Long userId);
}
