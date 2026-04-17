package com.solo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.solo.mapper")
public class SoloApplication {

    public static void main(String[] args) {
        SpringApplication.run(SoloApplication.class, args);
    }

}
