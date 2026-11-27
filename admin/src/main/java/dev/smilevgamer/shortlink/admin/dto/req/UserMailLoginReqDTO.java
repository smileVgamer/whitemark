package dev.smilevgamer.shortlink.admin.dto.req;

import lombok.Data;

/**
 * 邮箱验证码登录请求参数

 */
@Data
public class UserMailLoginReqDTO {

    /**
     * 邮箱
     */
    private String mail;

    /**
     * 邮箱验证码
     */
    private String code;
}
