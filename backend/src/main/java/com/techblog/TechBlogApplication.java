package com.techblog;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.techblog.mapper")
public class TechBlogApplication {
    public static void main(String[] args) {
        SpringApplication.run(TechBlogApplication.class, args);
    }
}
