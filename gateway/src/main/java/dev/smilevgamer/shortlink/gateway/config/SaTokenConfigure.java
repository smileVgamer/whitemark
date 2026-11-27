package dev.smilevgamer.shortlink.gateway.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaResponse;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import dev.smilevgamer.shortlink.gateway.dto.GatewayErrorResult;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

import java.util.List;

/**
 * Sa-Token 网关鉴权配置

 */
@Configuration
public class SaTokenConfigure {

    /**
     * 登录校验白名单：注册、登录（密码/验证码）、用户名/邮箱占用查询、验证码发送与找回密码
     * 必须精确匹配——旧实现按前缀匹配（startsWith），/user/login/xxx 之类的路径可绕过校验
     */
    private static final List<String> WHITE_PATH_LIST = List.of(
            "/api/short-link/admin/v1/user",
            "/api/short-link/admin/v1/user/login",
            "/api/short-link/admin/v1/user/login/mail-code",
            "/api/short-link/admin/v1/user/has-username",
            "/api/short-link/admin/v1/user/has-mail",
            "/api/short-link/admin/v1/user/send-code",
            "/api/short-link/admin/v1/user/forget-password");

    /**
     * 注册响应式鉴权过滤器，网关内统一校验 admin 签发的 Sa-Token 登录态
     */
    @Bean
    public SaReactorFilter saReactorFilter() {
        return new SaReactorFilter()
                .addInclude("/**")
                .setAuth(obj -> SaRouter.match("/api/short-link/**")
                        .notMatch(WHITE_PATH_LIST.toArray(new String[0]))
                        .check(r -> StpUtil.checkLogin()))
                .setError(e -> {
                    HttpStatus httpStatus = e instanceof NotLoginException ? HttpStatus.UNAUTHORIZED : HttpStatus.INTERNAL_SERVER_ERROR;
                    SaResponse response = SaHolder.getResponse();
                    response.setStatus(httpStatus.value());
                    // SaReactorFilter 对返回值仅做 String.valueOf，且默认 Content-Type 为 text/plain，需自行修正
                    response.setHeader("Content-Type", "application/json");
                    return JSON.toJSONString(GatewayErrorResult.builder()
                            .status(httpStatus.value())
                            .message(e instanceof NotLoginException ? "用户未登录或登录已过期" : "网关鉴权异常")
                            .build());
                });
    }
}
