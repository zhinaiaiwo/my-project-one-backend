package main.index.meprojectone.service.Impl;


import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.DTO.LoginDto;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.VO.UserInfo;
import main.index.meprojectone.service.AccountService;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AccountServiceImpl implements AccountService {

    //    用户登录
    @Override
    public Result<UserInfo> login(LoginDto loginDto) {
        log.info("loginDto = {}", loginDto.toString());

        UserInfo loginUser = new UserInfo();

        return Result.success(loginUser);
    }
}
