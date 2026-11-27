package dev.smilevgamer.shortlink.admin.common.biz.user;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.SneakyThrows;

/**
 * 用户信息传输过滤器
 */
public class UserTransmitFilter implements Filter {

    /**
     * Sa-Token 请求头名，与 application.yaml 中 sa-token.token-name 保持一致
     */
    private static final String SA_TOKEN_HEADER = "satoken";

    @SneakyThrows
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) {
        HttpServletRequest httpServletRequest = (HttpServletRequest) servletRequest;
        String token = httpServletRequest.getHeader(SA_TOKEN_HEADER);
        if (StrUtil.isNotBlank(token)) {
            // 仅做 token 到 loginId 的会话查询，不依赖请求上下文；无效或过期 token 返回 null
            Object loginId = StpUtil.getLoginIdByToken(token);
            if (loginId != null) {
                String username = loginId.toString();
                UserContext.setUser(new UserInfoDTO(username, username, null));
            }
        }
        try {
            filterChain.doFilter(servletRequest, servletResponse);
        } finally {
            UserContext.removeUser();
        }
    }
}
