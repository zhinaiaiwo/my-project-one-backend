package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.domain.entity.AdminBindRequest;
import main.index.meprojectone.Mapper.AdminBindRequestMapper;
import main.index.meprojectone.service.IAdminBindRequestService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 管理员绑定申请表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
public class AdminBindRequestServiceImpl extends ServiceImpl<AdminBindRequestMapper, AdminBindRequest> implements IAdminBindRequestService {

}
