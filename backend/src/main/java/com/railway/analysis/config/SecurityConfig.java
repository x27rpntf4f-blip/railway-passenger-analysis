package com.railway.analysis.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()  // 禁用CSRF保护以支持API调用
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/**").permitAll()  // 允许所有API端点无需认证
                .requestMatchers("/api/data/**").permitAll()  // 允许数据导入端点
                .anyRequest().permitAll()  // 允许其他请求
            )
            .httpBasic().disable()  // 禁用HTTP基本认证
            .formLogin().disable(); // 禁用表单登录

        return http.build();
    }
}