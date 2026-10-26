package com.student.manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 应用程序启动类（相当于前端项目中的 main.ts / index.ts 入口文件）
 *
 * 【Spring Boot 核心概念】
 * @SpringBootApplication 是一个组合注解，等价于同时加上：
 *   - @Configuration：表示这个类可以定义 Bean（类似 Vue 中 app.use() 注册插件）
 *   - @EnableAutoConfiguration：开启自动配置，Spring Boot 会根据 classpath 中的依赖自动配置组件
 *   - @ComponentScan：自动扫描当前包及子包下所有带 @Component/@Service/@Controller 等注解的类
 *
 * @EnableScheduling 开启定时任务支持（类似前端 setInterval，但由 Spring 管理生命周期）
 * @EnableAsync 开启异步方法支持（类似前端的 async/await，让方法可以在后台线程执行）
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class StudentManagerApplication {
    /**
     * 应用入口方法（相当于前端的 createApp().mount('#app')）
     * SpringApplication.run() 会启动内嵌的 Tomcat 服务器，初始化所有 Bean，启动整个应用
     */
    public static void main(String[] args) {
        SpringApplication.run(StudentManagerApplication.class, args);
    }
}
