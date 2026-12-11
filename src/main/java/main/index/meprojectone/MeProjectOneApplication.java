package main.index.meprojectone;

import main.index.meprojectone.config.DeepSeekProperties;
import main.index.meprojectone.config.JwtProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@MapperScan("main.index.meprojectone.Mapper")
@EnableConfigurationProperties({JwtProperties.class, DeepSeekProperties.class})
public class MeProjectOneApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeProjectOneApplication.class, args);
    }

}
