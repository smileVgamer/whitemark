package dev.smilevgamer.shortlink.admin.config;

import cn.dev33.satoken.same.SaSameUtil;
import cn.hutool.core.util.StrUtil;
import dev.smilevgamer.shortlink.admin.common.biz.user.UserContext;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * openFeign 微服务调用传递用户信息配置

 */
@Configuration
public class OpenFeignConfiguration {

    @Bean
    public RequestInterceptor requestInterceptor() {
        return template -> {
            // 同源令牌：project 端据此放行来自可信服务的远程调用
            template.header(SaSameUtil.SAME_TOKEN, SaSameUtil.getToken());
            // 用户上下文来自 Sa-Token 会话，未登录调用（如定时任务）不透传用户信息
            if (StrUtil.isNotBlank(UserContext.getUsername())) {
                template.header("username", UserContext.getUsername());
            }
        };
    }
}
