package main.index.meprojectone.service;


import com.baomidou.mybatisplus.spring.service.IService;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.User;

public interface SendVerificationCodeService extends IService<User> {


    Result<String> GetLoginVerificationCode(String email);

    Result<String> GetRegisterVerificationCode(String email);
}
