package main.index.meprojectone.service;

import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.LoginDto;
import main.index.meprojectone.domain.dto.PasswordDto;
import main.index.meprojectone.domain.dto.ProFileDto;
import main.index.meprojectone.domain.dto.RegisterDto;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.domain.vo.AdminListVo;
import main.index.meprojectone.domain.vo.ProFileVo;

import java.util.List;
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

    Result<Map<String, Object>> userLogin(LoginDto loginDto);

    Result<Map<String, Object>> refreshToken(String refreshToken);

    Result<String> Register(RegisterDto registerDto);

    Result<List<AdminListVo>> getAdminList();

    Result<List<AdminListVo>> getAdminListByName(String name);

    Result<ProFileVo> getUserProFile(Long userId);

    Result<ProFileVo> updateUser(ProFileDto proFileDto);

    Result<String> updatePassword(Long userId, PasswordDto passwordDto);
}
