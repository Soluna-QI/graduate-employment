package com.employment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class EmploymentSystemApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(EmploymentSystemApplication.class);
        Environment env = app.run(args).getEnvironment();
        String port = env.getProperty("server.port", "8080");
        
        System.out.println("========================================");
        System.out.println("毕业生就业管理系统后端服务已启动！");
        System.out.println("访问地址: http://localhost:" + port);
        System.out.println("========================================");
    }
}
