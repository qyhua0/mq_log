package top.modelx.log;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;



/**
 * 启动类
 * @author hua
 * @date 2025/7/7
 */
@SpringBootApplication
@EnableScheduling
public class MqLogApplication {

    public static void main(String[] args) {
        SpringApplication.run(MqLogApplication.class, args);
    }

}
