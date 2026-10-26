package com.student.manager.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 配置类
 *
 * 【Redis 是什么？】
 * Redis 是一个内存数据库（数据存在内存中，读写速度极快）
 * 常见用途：缓存、Session 存储、计数器、分布式锁等
 * 类似前端的 Map/Object 缓存，但支持持久化、过期策略、分布式共享
 *
 * 【@ConditionalOnClass】
 * 条件注解：只有当 classpath 中存在指定类时才创建这个 Bean
 * 这里表示只有引入了 Redis 依赖才启用 Redis 配置
 * 当前项目 dev 环境排除了 Redis 自动配置，所以这个配置实际上不会生效
 * 但保留了这个类，方便将来需要时启用
 *
 * 【为什么要自定义 RedisTemplate？】
 * 默认的 RedisTemplate 使用 JDK 序列化（存进去的是二进制乱码）
 * 自定义后使用 JSON 序列化，存进去的是可读的 JSON 字符串，方便调试
 */
@Configuration
@ConditionalOnClass(RedisTemplate.class)
public class RedisConfig {

    /**
     * 自定义 RedisTemplate 的序列化方式
     *
     * @param factory Redis 连接工厂（Spring Boot 自动创建）
     * @return 配置好序列化方式的 RedisTemplate
     *
     * 【序列化配置说明】
     * Key 用 String 序列化 → Redis 中的 key 是可读字符串
     * Value 用 JSON 序列化 → Redis 中的 value 是 JSON 格式
     * 类似前端的 localStorage.setItem(key, JSON.stringify(value))
     */
    @Bean
    @ConditionalOnBean(RedisConnectionFactory.class)
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        // Key 使用 String 序列化器
        template.setKeySerializer(new StringRedisSerializer());
        // Value 使用 JSON 序列化器（Java 对象 → JSON 字符串 → Redis）
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        // Hash 类型的 key 也用 String 序列化器
        template.setHashKeySerializer(new StringRedisSerializer());
        // Hash 类型的 value 也用 JSON 序列化器
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.afterPropertiesSet();
        return template;
    }
}
