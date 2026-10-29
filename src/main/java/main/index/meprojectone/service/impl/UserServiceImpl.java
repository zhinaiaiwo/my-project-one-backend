package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.DTO.LoginDto;
import main.index.meprojectone.domain.DTO.RegisterDto;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.enums.userType;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.IUserService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.regex.Pattern;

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


    // 预编译，避免每次调用都重新编译正则
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{8,16}$");

    @Override
    public Result<String> Register(RegisterDto registerDto) {

        if (registerDto.getPassword() == null || !PASSWORD_PATTERN.matcher(registerDto.getPassword()).matches()) {
            throw new BizException("密码必须为8~16位，且同时包含字母和数字，或者为哦空");
//            return Result.error(500, "密码必须为8~16位，且同时包含字母和数字");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().eq(User::getEmail, registerDto.getEmail());

        if (baseMapper.selectCount(queryWrapper) > 0) {
            throw new BizException("用户已存在");
        }

        // TODO 邮箱验证码部分在这添加


        User user = User.builder()
                .username(registerDto.getUsername())
                .password(registerDto.getPassword())
                .email(registerDto.getEmail())
                .role(userType.valueOf(registerDto.getUserType()))
                .createTime(LocalDateTime.now())
                .build();

        save(user);

        return Result.success();
    }

    @Override
    public Result<Map<String, Integer>> userLogin(LoginDto loginDto) {


        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().eq(User::getEmail, loginDto.getEmail()).eq(User::getRole, loginDto.getUserType());

        User user = baseMapper.selectOne(queryWrapper);


        return Result.success();
    }
}
