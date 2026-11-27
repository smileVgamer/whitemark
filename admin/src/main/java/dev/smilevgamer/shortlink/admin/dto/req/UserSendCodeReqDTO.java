package dev.smilevgamer.shortlink.admin.dto.req;

import lombok.Data;

/**
 * 发送邮箱验证码请求参数

 */
@Data
public class UserSendCodeReqDTO {

    /**
     * 邮箱
     */
    private String mail;
}
