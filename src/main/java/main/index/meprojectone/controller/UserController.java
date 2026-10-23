package main.index.meprojectone.controller;

import lombok.RequiredArgsConstructor;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.DTO.LoginDto;
import main.index.meprojectone.service.IUserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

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


    @PostMapping("/user")
    Result<Map<String, Integer>> UserLogin(@RequestBody LoginDto loginDto) {

        return userService.userLogin(loginDto);
    }
}
