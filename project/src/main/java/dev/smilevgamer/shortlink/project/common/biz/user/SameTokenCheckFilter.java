package dev.smilevgamer.shortlink.project.common.biz.user;

import cn.dev33.satoken.exception.SameTokenInvalidException;
import cn.dev33.satoken.same.SaSameUtil;
import com.alibaba.fastjson2.JSON;
import dev.smilevgamer.shortlink.project.common.convention.errorcode.BaseErrorCode;
import dev.smilevgamer.shortlink.project.common.convention.result.Results;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * 同源令牌校验过滤器
 * <p>
 * /api/short-link/v1/** 中台接口仅接受经网关转发或 admin 远程调用进来的请求，
 * 请求头必须携带有效的同源令牌；短链接跳转 /{short-uri} 与 /page/notfound 为公开链路，不经此校验。
 */
public class SameTokenCheckFilter implements Filter {

    /**
     * 受同源令牌保护的路径前缀，覆盖全部中台接口
     */
    private static final String PROTECTED_PREFIX = "/api/short-link/v1/";

    /**
     * 路径参数（;param 形式，运行至下一个 / 或路径末尾）——Spring MVC 匹配时忽略路径参数，
     * 若不剥离，/api/short-link/v1;a=1/create 可绕过前缀匹配
     */
    private static final Pattern PATH_PARAM_PATTERN = Pattern.compile(";[^/]*");

    @SneakyThrows
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        if (isProtectedPath(request.getRequestURI())) {
            try {
                SaSameUtil.checkToken(request.getHeader(SaSameUtil.SAME_TOKEN));
            } catch (SameTokenInvalidException e) {
                writeUnauthorized(response);
                return;
            }
        }
        filterChain.doFilter(servletRequest, servletResponse);
    }

    /**
     * 判断路径是否落在同源令牌保护范围内
     */
    static boolean isProtectedPath(String requestUri) {
        return requestUri != null
                && PATH_PARAM_PATTERN.matcher(requestUri).replaceAll("").startsWith(PROTECTED_PREFIX);
    }

    /**
     * 直连本服务且无有效同源令牌的请求，统一返回 401 与 Result 结构错误体
     */
    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(
                Results.failure(BaseErrorCode.CLIENT_ERROR.code(), "同源令牌校验失败，请求来源不可信")));
    }
}
