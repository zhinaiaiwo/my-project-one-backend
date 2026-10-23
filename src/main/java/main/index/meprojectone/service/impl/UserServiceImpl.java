package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.DTO.LoginDto;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.service.IUserService;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * <p>
 * 用户表（普通用户 / 健康管理员） 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public Result<Map<String, Integer>> userLogin(LoginDto loginDto) {


        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().eq(User::getEmail, loginDto.getEmail()).eq(User::getRole, loginDto.getUserType());

        User user = baseMapper.selectOne(queryWrapper);


        return Result.success();
    }
}
