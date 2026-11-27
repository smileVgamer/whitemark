package dev.smilevgamer.shortlink.gateway.filter;

import cn.dev33.satoken.same.SaSameUtil;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 同源令牌与可信用户名透传过滤器
 * <p>
 * 登录校验（SaReactorFilter）通过后、路由转发前执行：注入同源令牌供 project 校验请求来自网关或可信服务；
 * 以 satoken 会话解析出的用户名覆写客户端 username 头，并剥离可伪造的 userId / realName。
 * 与 SaReactorFilter 一致，以同步方式读 Redis。
 */
@Component
public class SameTokenTransmitGlobalFilter implements GlobalFilter, Ordered {

    /**
     * Sa-Token 会话请求头名，与 application.yaml 中 sa-token.token-name 保持一致
     */
    private static final String SA_TOKEN_HEADER = "satoken";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String token = exchange.getRequest().getHeaders().getFirst(SA_TOKEN_HEADER);
        // 无效或过期 token 返回 null，白名单路径可能携带任意 token 进来
        Object loginId = token != null && !token.isBlank() ? StpUtil.getLoginIdByToken(token) : null;
        ServerHttpRequest newRequest = exchange.getRequest().mutate()
                .headers(headers -> {
                    // 覆写而非追加，客户端伪造的同源令牌头不生效
                    headers.set(SaSameUtil.SAME_TOKEN, SaSameUtil.getToken());
                    if (loginId != null) {
                        headers.set("username", loginId.toString());
                    } else {
                        headers.remove("username");
                    }
                    headers.remove("userId");
                    headers.remove("realName");
                })
                .build();
        return chain.filter(exchange.mutate().request(newRequest).build());
    }

    @Override
    public int getOrder() {
        // 先于负载均衡与路由转发过滤器执行
        return -100;
    }
}
