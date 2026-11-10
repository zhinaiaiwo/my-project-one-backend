package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.AdminInvite;
import main.index.meprojectone.domain.vo.Admin.InviteAdminVo;

import java.util.List;

/**
 * <p>
 * 管理员邀请码表 服务类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface IAdminInviteService extends IService<AdminInvite> {

    Result<List<InviteAdminVo>> getAdminInvite(Long adminId);

    Result<String> createInvite(Long adminId);
}
