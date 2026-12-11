package main.index.meprojectone.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;import main.index.meprojectone.common.AuthChecks;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.UserContext;
import main.index.meprojectone.domain.dto.LoginDto;
import main.index.meprojectone.domain.dto.PasswordDto;
import main.index.meprojectone.domain.dto.ProFileDto;
import main.index.meprojectone.domain.dto.RefreshTokenDto;
import main.index.meprojectone.domain.dto.RegisterDto;
import main.index.meprojectone.domain.vo.AdminListVo;
import main.index.meprojectone.domain.vo.ProFileVo;
import main.index.meprojectone.service.IUserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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

    private final IUserService userService;

    /** 登录接口：成功返回用户信息 + accessToken / refreshToken。 */
    @PostMapping("/login")
    Result<Map<String, Object>> userLogin(@RequestBody LoginDto loginDto) {
        return userService.userLogin(loginDto);
    }

    /** 使用 refreshToken 换取新的 accessToken。 */
    @PostMapping("/refresh")
    Result<Map<String, Object>> refreshToken(@RequestBody RefreshTokenDto refreshTokenDto) {
        return userService.refreshToken(refreshTokenDto.getRefreshToken());
    }

    /** 注册接口。 */
    @PutMapping("/register")
    Result<String> userRegister(@Valid @RequestBody RegisterDto registerDto) {
        return userService.Register(registerDto);
    }

    /** 获取管理员列表。 */
    @GetMapping("/getAdminList")
    public Result<List<AdminListVo>> getAdminList() {
        return userService.getAdminList();
    }

    @GetMapping("/getAdminListByName")
    public Result<List<AdminListVo>> getAdminListByName(@RequestParam("name") String name) {
        return userService.getAdminListByName(name);
    }

    @GetMapping("/getUserProFile")
    public Result<ProFileVo> getUserProFile(@RequestParam("userId") Long userId) {
        if (!UserContext.isAdmin()) {
            AuthChecks.requireSelf(userId);
        }
        return userService.getUserProFile(userId);
    }

    @PostMapping("/updateUsers")
    public Result<ProFileVo> updateUsers(@Valid @RequestBody ProFileDto proFileDto) {
        AuthChecks.requireSelf(proFileDto.getId());
        return userService.updateUser(proFileDto);
    }

    @PostMapping("/updatePassword")
    public Result<String> updatePassword(@RequestParam("userId") Long userId,
                                         @RequestBody PasswordDto passwordDto) {
        AuthChecks.requireSelf(userId);
        return userService.updatePassword(userId, passwordDto);
    }
}
