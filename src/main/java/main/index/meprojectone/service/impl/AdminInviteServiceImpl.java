package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.domain.entity.AdminInvite;
import main.index.meprojectone.Mapper.AdminInviteMapper;
import main.index.meprojectone.service.IAdminInviteService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 管理员邀请码表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
public class AdminInviteServiceImpl extends ServiceImpl<AdminInviteMapper, AdminInvite> implements IAdminInviteService {

}
