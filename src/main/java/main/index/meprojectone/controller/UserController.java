package main.index.meprojectone.controller;

import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.dto.LoginDto;
import main.index.meprojectone.domain.dto.PasswordDto;
import main.index.meprojectone.domain.dto.ProFileDto;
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

    /**
     * 获取管理员列表
     * @return  管理员的基本信息
     */
    @GetMapping("/getAdminList")
    public Result<List<AdminListVo>> getAdminList() {
        return userService.getAdminList();
    }

    @GetMapping("/getAdminListByName")
    public Result<List<AdminListVo>> getAdminListByName(@RequestParam("name") String name) {
        return userService.getAdminListByName(name);
    }

    @GetMapping("/getUserProFile")
    public Result<ProFileVo> getUpdateUser(@RequestParam("userId") Long userId){
        return userService.getUserProFile(userId);
    }


    @PostMapping("/updateUsers")
    public Result<ProFileVo> updateUsers(@RequestBody ProFileDto proFileDto){
        return userService.updateUser(proFileDto);
    }

    @PostMapping("/updatePassword")
    public Result<String> updatePassword(@RequestParam("userId") Long userId, @RequestBody PasswordDto passwordDto){
        return userService.updatePassword(userId, passwordDto);
    }
}
