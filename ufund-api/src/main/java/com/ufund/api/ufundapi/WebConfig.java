package com.ufund.api.ufundapi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ufund.api.ufundapi.interceptor.LogInterceptor;
import com.ufund.api.ufundapi.interceptor.UserInterceptor;

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

    private final LogInterceptor logInterceptor;
    private final UserInterceptor userInterceptor;

    public WebConfig(LogInterceptor logInterceptor, UserInterceptor userInterceptor){
        this.logInterceptor=logInterceptor;
        this.userInterceptor=userInterceptor;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry){
        registry.addInterceptor(logInterceptor);
        registry.addInterceptor(userInterceptor).addPathPatterns("/**").excludePathPatterns("/users/login", "/error");
    }
}