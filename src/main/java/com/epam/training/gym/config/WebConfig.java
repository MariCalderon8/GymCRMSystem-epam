package com.epam.training.gym.config;

import com.epam.training.gym.interceptor.AuthenticationInterceptor;
import com.epam.training.gym.interceptor.LoggingInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

    private final AuthenticationInterceptor authenticationInterceptor;
    private final LoggingInterceptor loggingInterceptor;

    public WebConfig(AuthenticationInterceptor authenticationInterceptor, LoggingInterceptor loggingInterceptor) {
        this.authenticationInterceptor = authenticationInterceptor;
        this.loggingInterceptor = loggingInterceptor;
    }

    /**
     * Registers the interceptors for API requests.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Logging
        registry.addInterceptor(loggingInterceptor).addPathPatterns("/api/v1/**").order(0);

        // Authentication
        registry.addInterceptor(authenticationInterceptor).addPathPatterns("/api/v1/**");
    }
}