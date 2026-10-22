package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.service.IUserService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户表（普通用户 / 健康管理员） 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

}
