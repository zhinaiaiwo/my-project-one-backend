package main.index.meprojectone;

import main.index.meprojectone.Utils.jwtUtil;
import main.index.meprojectone.common.jwtValue;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MeProjectOneApplicationTests {

    @Test
    void contextLoads() {
        System.out.println(jwtValue.getUserValueAccess());
    }

    @Test
    void Test1() {
        System.out.println(jwtUtil.genToken(50L));
    }

    @Test
    void Test2() {
        System.out.println(jwtUtil.parseToken("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjUwLCJleHAiOjE3OTM4NDg5OTR9.TGiwTSjTkPVgbGHfx6o-VCS9acD2n_UI49_8QIFwR_8"));
    }


    @Test
    void Test3() {
        System.out.println(jwtUtil.resolveToken("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjUwLCJleHAiOjE3OTM4NDg5OTR9.TGiwTSjTkPVgbGHfx6o-VCS9acD2n_UI49_8QIFwR_8"));
    }
}
