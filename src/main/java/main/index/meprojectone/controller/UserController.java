package main.index.meprojectone.controller;

import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.LoginDto;
import main.index.meprojectone.domain.dto.RegisterDto;
import main.index.meprojectone.service.IUserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <p>
 * 用户表（普通用户 / 健康管理员） 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-10-22
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final IUserService  userService;

    /**
     * 登录接口
     * @param loginDto
     * @return
     */
    @PostMapping("/login")
    Result<Map<String, Object>> UserLogin(@RequestBody LoginDto loginDto) {
        return userService.userLogin(loginDto);
    }

    /**
     * 注册接口
     * @param registerDto
     * @return
     */
    @PutMapping("/register")
    Result<String> UserRegister(@RequestBody RegisterDto registerDto) {


        return userService.Register(registerDto);
    }
}
