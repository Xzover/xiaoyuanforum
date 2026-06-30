package com.example.common.config;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//配置类声明：springboot 启动时加载
//WebMvcConfigurer 自带坑位①：配置拦截器，重写谁实现谁，spring回调机制
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private JWTInterceptor jwtInterceptor;
    //拦截器配置
//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(jwtInterceptor)  // ① 告诉 Spring："我要加一个拦截器"
//                .addPathPatterns("/**")         // 拦截所有请求
//                .excludePathPatterns("/")       //除了。。。
//                .excludePathPatterns("/login", "/register", "/files/**", "/stats/**", "/comment/selectByPostId/**")
//                .excludePathPatterns("/like/**");
//    }

    //静态资源路径映射
    //图导航：/upload/xxx 对应硬盘上的哪个文件夹
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 访问路径：/upload/**
        // 真实路径：项目目录下的 files/
        registry
                .addResourceHandler("/upload/**")     // ① 当浏览器访问 /upload/xxx 时
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/files/");   // ② 去这个真实路径找文件
    }
}
