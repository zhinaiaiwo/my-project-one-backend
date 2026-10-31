package main.index.meprojectone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Mapper.UserMapper;
import main.index.meprojectone.Utils.SendVerificationCodeUtil;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.domain.entity.User;
import main.index.meprojectone.expception.BizException;
import main.index.meprojectone.service.SendVerificationCodeService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendVerificationServiceImpl extends ServiceImpl<UserMapper, User> implements SendVerificationCodeService {

    private final SendVerificationCodeUtil sendVerificationCodeUtil;

    @Override
    public Result<String> GetLoginVerificationCode(String email) {

        if (!baseMapper.exists(new LambdaQueryWrapper<User>().eq(User::getEmail, email))) {
            throw new BizException("用户不存在");
        }

        try {
            sendVerificationCodeUtil.SendVerificationCode(email);
        } catch (BizException e) {
            throw new BizException("验证码发送失败");
        }

        return Result.success("验证码发送成功");
    }


    @Override
    public Result<String> GetRegisterVerificationCode(String email) {

        if (email == null || email.isEmpty()) throw new BizException("请输入邮箱");

        if (baseMapper.exists(new LambdaQueryWrapper<User>().eq(User::getEmail, email))) {
            throw new BizException("用户已存在");
        }

        try {
            sendVerificationCodeUtil.SendVerificationCode(email);
        } catch (BizException e) {
            throw new BizException("验证码发送失败");
        }

        return Result.success("验证码发送成功");
    }
}
