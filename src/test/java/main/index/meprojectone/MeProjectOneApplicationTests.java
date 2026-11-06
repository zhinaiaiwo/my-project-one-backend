package main.index.meprojectone;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import main.index.meprojectone.Mapper.UserEmergencyContactMapper;
import main.index.meprojectone.Utils.SendVerificationCodeUtil;
import main.index.meprojectone.Utils.jwtUtil;
import main.index.meprojectone.common.Emergency;
import main.index.meprojectone.common.jwtValue;
import main.index.meprojectone.domain.entity.UserEmergencyContact;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
class MeProjectOneApplicationTests {

    @Autowired
    private SendVerificationCodeUtil sendVerificationCodeUtil;

    @Autowired
    private UserEmergencyContactMapper userEmergencyContactMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void contextLoads() {
        System.out.println(jwtValue.getUserValueAccess());
    }

    @Test
    void Test1() {
//        System.out.println(jwtUtil.genToken(50L));
    }

    @Test
    void Test2() {
//        System.out.println(jwtUtil.parseToken("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjUwLCJleHAiOjE3OTM4NDg5OTR9.TGiwTSjTkPVgbGHfx6o-VCS9acD2n_UI49_8QIFwR_8"));
    }


    @Test
    void Test3() {
        System.out.println(jwtUtil.resolveToken("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjUwLCJleHAiOjE3OTM4NDg5OTR9.TGiwTSjTkPVgbGHfx6o-VCS9acD2n_UI49_8QIFwR_8"));
    }

    @Test
    void Test4() {
        System.out.println(sendVerificationCodeUtil.VerificationCode());
    }

    @Test
    void Test5() {
//        System.out.println(sendVerificationCodeUtil.SendVerificationCode("192845124@qq.com"));
    }

    @Test
    void Test6(){
        System.out.println(passwordEncoder.encode("123456"));
    }

    @Test
    void Test7(){
        System.out.println(passwordEncoder.matches("123456", "$2a$10$pG7T21VdWnnj0lH8wDCVI.ub4DE2wdFsVWQFFtz4VIiqQW5adJ5pO"));
        System.out.println(passwordEncoder.matches("$2a$10$pG7T21VdWnnj0lH8wDCVI.ub4DE2wdFsVWQFFtz4VIiqQW5adJ5pO", "123456"));
    }

    @Test
    void Test8() {


        UserEmergencyContact userEmergencyContact = userEmergencyContactMapper.selectOne(new LambdaQueryWrapper<UserEmergencyContact>().eq(UserEmergencyContact::getUserId, 1));

        System.out.println(userEmergencyContact.getUserId());

    }
}
