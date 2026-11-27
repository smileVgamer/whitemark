package dev.smilevgamer.shortlink.project.config;

import dev.smilevgamer.shortlink.project.common.biz.user.SameTokenCheckFilter;
import dev.smilevgamer.shortlink.project.common.biz.user.UserTransmitInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 用户配置自动装配

 */
@Configuration(value = "userConfigurationByProject")
@RequiredArgsConstructor
public class UserConfiguration implements WebMvcConfigurer {

    private final UserTransmitInterceptor userTransmitInterceptor;

    /**
     * 用户信息传递过滤器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userTransmitInterceptor)
                .addPathPatterns("/**");
    }

    /**
     * 同源令牌校验过滤器：中台接口仅放行经网关或可信服务进来的请求
     */
    @Bean
    public FilterRegistrationBean<SameTokenCheckFilter> sameTokenCheckFilter() {
        FilterRegistrationBean<SameTokenCheckFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SameTokenCheckFilter());
        registration.addUrlPatterns("/*");
        // 鉴权边界先于其余过滤器执行，未通过校验的请求不进入后续链路
        registration.setOrder(-100);
        return registration;
    }
}