package org.example.campussecondhandplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class)
@EnableJpaAuditing
@EnableCaching
@EnableScheduling
public class CampusSecondhandPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusSecondhandPlatformApplication.class, args);
        System.out.println("校园二手交易平台启动成功！");
        System.out.println("访问地址: http://localhost:8081/api");
    }
}