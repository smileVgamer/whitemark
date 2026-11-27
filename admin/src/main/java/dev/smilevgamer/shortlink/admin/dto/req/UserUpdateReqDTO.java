package dev.smilevgamer.shortlink.admin.dto.req;

import lombok.Data;

/**
 * 用户修改请求参数

 */
@Data
public class UserUpdateReqDTO {

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;
}
