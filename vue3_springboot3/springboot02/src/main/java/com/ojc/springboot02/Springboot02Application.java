package com.ojc.springboot02;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.ojc.springboot02.mapper")
class Springboot02Application {

  public static void main(String[] args) {
    SpringApplication.run(Springboot02Application.class, args);
  }

}
