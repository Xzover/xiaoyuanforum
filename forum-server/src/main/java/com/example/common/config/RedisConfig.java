package com.example.common.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
//
//Spring Boot 默认的 Redis 序列化方式很糟糕，会导致你看到一堆乱码。
//不进行自定义配置，则使用默认的序列化方式，中文会以十六进制形式展示（其实操作redis cil--raw 也能解决）
// 使用 StringRedisSerializer + GenericJackson2JsonRedisSerializer，统一JSON格式
@Configuration  // ① 告诉 Spring 这是一个配置类
public class RedisConfig {
    // 组合/代理 (Composition/Delegation): 类内部持有其他对象的引用，并通过方法暴露出去。
    // 该方法返回一个配置好的 RedisTemplate 实例。
    // 它通过组合 RedisConnectionFactory 来管理与 Redis 服务器的连接，
    // 并提供了 opsForValue(), opsForZSet() 等操作接口。
    // RedisTemplate 本身是一个核心工具类。
    // redisTemplate便成了RedisTemplate<String, Object>的一个对象
    @Bean  // ② 告诉 Spring 这个方法返回的对象要交给容器管理
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        // ③ 创建 RedisTemplate 对象（操作 Redis 的核心工具）
        RedisTemplate<String, Object> template = new RedisTemplate<>();

        // ④ 注入连接工厂（Spring 自动提供，负责连接 Redis 服务器）
        template.setConnectionFactory(connectionFactory);

        // ========== 关键部分：设置序列化器 ==========

        // ⑤ key 的序列化：用 String 方式
        template.setKeySerializer(new StringRedisSerializer());

        // ⑥ value 的序列化：用 JSON 方式
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());

        // ⑦ hash 结构的 field 序列化：用 String 方式
        template.setHashKeySerializer(new StringRedisSerializer());

        // ⑧ hash 结构的 value 序列化：用 JSON 方式
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());

        return template;
    }
}