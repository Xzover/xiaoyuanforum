package com.example;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ==============================
 * 校园论坛系统 — 主启动类
 * ==============================
 *
 * 【架构说明】
 * 本项目采用经典三层架构：Controller(控制层) → Service(业务层) → Mapper(数据访问层)
 * 每一层职责明确：
 *   - Controller：接收HTTP请求，参数校验，调用Service，返回Result统一响应
 *   - Service：编写核心业务逻辑，调用Mapper操作数据库
 *   - Mapper：MyBatis接口 + XML映射文件，执行SQL语句操作数据库
 *
 * 【关键注解】
 * @SpringBootApplication  = @Configuration + @EnableAutoConfiguration + @ComponentScan
 *   标记此类为SpringBoot启动类，自动装配所有Bean
 * @MapperScan("com.example.mapper")
 *   扫描Mapper接口所在的包，让MyBatis自动生成实现类（动态代理）
 */
@SpringBootApplication
@MapperScan("com.example.mapper")
public class ForumApplication {
    public static void main(String[] args) {
        SpringApplication.run(ForumApplication.class, args);
    }
}
