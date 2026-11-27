package dev.smilevgamer.shortlink.admin.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import dev.smilevgamer.shortlink.admin.common.biz.user.UserContext;
import dev.smilevgamer.shortlink.admin.common.convention.exception.ClientException;
import dev.smilevgamer.shortlink.admin.common.convention.result.Result;
import dev.smilevgamer.shortlink.admin.common.convention.result.Results;
import dev.smilevgamer.shortlink.admin.dto.req.UserForgetPasswordReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserLoginReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserMailLoginReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserRegisterReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserSendCodeReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserUpdateReqDTO;
import dev.smilevgamer.shortlink.admin.dto.resp.UserActualRespDTO;
import dev.smilevgamer.shortlink.admin.dto.resp.UserLoginRespDTO;
import dev.smilevgamer.shortlink.admin.dto.resp.UserRespDTO;
import dev.smilevgamer.shortlink.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户管理控制层

 */
@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 根据用户名查询用户信息
     */
    @GetMapping("/api/short-link/admin/v1/user/{username}")
    public Result<UserRespDTO> getUserByUsername(@PathVariable("username") String username) {
        return Results.success(userService.getUserByUsername(username));
    }

    /**
     * 根据用户名查询无脱敏用户信息（仅允许查询当前登录用户本人）
     */
    @GetMapping("/api/short-link/admin/v1/actual/user/{username}")
    public Result<UserActualRespDTO> getActualUserByUsername(@PathVariable("username") String username) {
        if (!StrUtil.equals(username, UserContext.getUsername())) {
            throw new ClientException("仅允许查询当前登录用户本人的信息");
        }
        return Results.success(BeanUtil.toBean(userService.getUserByUsername(username), UserActualRespDTO.class));
    }

    /**
     * 查询用户名是否可用
     */
    @GetMapping("/api/short-link/admin/v1/user/has-username")
    public Result<Boolean> hasUsername(@RequestParam("username") String username) {
        return Results.success(userService.hasUsername(username));
    }

    /**
     * 查询邮箱是否可用
     */
    @GetMapping("/api/short-link/admin/v1/user/has-mail")
    public Result<Boolean> hasMail(@RequestParam("mail") String mail) {
        return Results.success(userService.hasMail(mail));
    }

    /**
     * 发送邮箱验证码
     */
    @PostMapping("/api/short-link/admin/v1/user/send-code")
    public Result<Void> sendCode(@RequestBody UserSendCodeReqDTO requestParam) {
        userService.sendCode(requestParam.getMail());
        return Results.success();
    }

    /**
     * 注册用户
     */
    @PostMapping("/api/short-link/admin/v1/user")
    public Result<Void> register(@RequestBody UserRegisterReqDTO requestParam) {
        userService.register(requestParam);
        return Results.success();
    }

    /**
     * 忘记密码（邮箱验证码重置）
     */
    @PostMapping("/api/short-link/admin/v1/user/forget-password")
    public Result<Void> forgetPassword(@RequestBody UserForgetPasswordReqDTO requestParam) {
        userService.forgetPassword(requestParam);
        return Results.success();
    }

    /**
     * 修改用户
     */
    @PutMapping("/api/short-link/admin/v1/user")
    public Result<Void> update(@RequestBody UserUpdateReqDTO requestParam) {
        userService.update(requestParam);
        return Results.success();
    }

    /**
     * 用户登录（用户名或邮箱 + 密码）
     */
    @PostMapping("/api/short-link/admin/v1/user/login")
    public Result<UserLoginRespDTO> login(@RequestBody UserLoginReqDTO requestParam) {
        return Results.success(userService.login(requestParam));
    }

    /**
     * 用户登录（邮箱 + 验证码）
     */
    @PostMapping("/api/short-link/admin/v1/user/login/mail-code")
    public Result<UserLoginRespDTO> loginByMailCode(@RequestBody UserMailLoginReqDTO requestParam) {
        return Results.success(userService.loginByMailCode(requestParam));
    }

    /**
     * 检查用户是否登录
     */
    @GetMapping("/api/short-link/admin/v1/user/check-login")
    public Result<Boolean> checkLogin() {
        return Results.success(userService.checkLogin());
    }

    /**
     * 用户退出登录
     */
    @DeleteMapping("/api/short-link/admin/v1/user/logout")
    public Result<Void> logout() {
        userService.logout();
        return Results.success();
    }
}
