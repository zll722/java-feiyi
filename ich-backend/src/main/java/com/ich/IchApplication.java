package com.ich;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 山东省非物质文化遗产管理系统 — 启动入口
 */
@SpringBootApplication
@MapperScan("com.ich.mapper")
public class IchApplication {
    public static void main(String[] args) {
        SpringApplication.run(IchApplication.class, args);
    }
}
