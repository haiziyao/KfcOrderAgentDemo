package com.hzy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 作者：亥子曜
 * -后之览者，亦将有感于斯文
 */

@MapperScan("com.hzy.mapper")
@SpringBootApplication
public class KFCApplication {
    public static void main(String[] args) {
        SpringApplication.run(KFCApplication.class, args);
    }
}
