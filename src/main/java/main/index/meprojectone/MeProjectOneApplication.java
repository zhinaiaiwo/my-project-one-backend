package main.index.meprojectone;

import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.annotation.MapperScans;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("main.index.meprojectone.Mapper")
public class MeProjectOneApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeProjectOneApplication.class, args);
    }

}
