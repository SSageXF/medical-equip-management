package com.example.medical.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 全局跨域配置
 * 允许前端跨域访问所有接口
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * 方式1：使用 WebMvcConfigurer 配置跨域（推荐）
     * 适用于 Spring MVC 的跨域配置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // 允许所有路径
                .allowedOriginPatterns("*")  // 允许所有来源（生产环境建议指定具体域名）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")  // 允许的HTTP方法
                .allowedHeaders("*")  // 允许所有请求头
                .allowCredentials(true)  // 允许携带凭证（如Cookie）
                .maxAge(3600);  // 预检请求的缓存时间（秒）
    }

    /**
     * 方式2：使用 CorsFilter 过滤器配置跨域（备选方案）
     * 如果上面的 addCorsMappings 方式不生效，可以取消注释此方法
     * 注意：两种方式同时启用可能会有冲突，建议只使用一种
     */
    // @Bean
    // public CorsFilter corsFilter() {
    //     UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    //     CorsConfiguration config = new CorsConfiguration();
    //     
    //     // 允许所有来源（生产环境建议指定具体域名，如：http://localhost:3000）
    //     config.addAllowedOriginPattern("*");
    //     
    //     // 允许所有请求头
    //     config.addAllowedHeader("*");
    //     
    //     // 允许所有HTTP方法
    //     config.addAllowedMethod("*");
    //     
    //     // 允许携带凭证
    //     config.setAllowCredentials(true);
    //     
    //     // 预检请求的缓存时间
    //     config.setMaxAge(3600L);
    //     
    //     // 对所有路径应用此配置
    //     source.registerCorsConfiguration("/**", config);
    //     
    //     return new CorsFilter(source);
    // }
}

