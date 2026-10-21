package main.index.meprojectone.service;


import main.index.meprojectone.DTO.LoginDto;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.VO.UserInfo;

public interface AccountService {

//    用户登录
    Result<UserInfo> login(LoginDto loginDto);
}
