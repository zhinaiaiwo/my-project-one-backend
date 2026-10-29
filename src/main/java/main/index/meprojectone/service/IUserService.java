package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.DTO.LoginDto;
import main.index.meprojectone.domain.DTO.RegisterDto;
import main.index.meprojectone.domain.entity.User;

import java.util.Map;

/**
 * <p>
 * 用户表（普通用户 / 健康管理员） 服务类
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
public interface IUserService extends IService<User> {

    Result<Map<String, Integer>> userLogin(LoginDto loginDto);

    Result<String> Register(RegisterDto registerDto) ;
}
