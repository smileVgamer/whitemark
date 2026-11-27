package dev.smilevgamer.shortlink.admin.dto.req;

import lombok.Data;

/**
 * 忘记密码请求参数

 */
@Data
public class UserForgetPasswordReqDTO {

    /**
     * 邮箱
     */
    private String mail;

    /**
     * 邮箱验证码
     */
    private String code;

    /**
     * 新密码
     */
    private String password;
}
