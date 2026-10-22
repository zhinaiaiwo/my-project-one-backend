package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.domain.entity.UserEmergencyContact;
import main.index.meprojectone.Mapper.UserEmergencyContactMapper;
import main.index.meprojectone.service.IUserEmergencyContactService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 应急联系人表（与用户一对一） 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
public class UserEmergencyContactServiceImpl extends ServiceImpl<UserEmergencyContactMapper, UserEmergencyContact> implements IUserEmergencyContactService {

}
