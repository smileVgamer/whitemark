package dev.smilevgamer.shortlink.admin.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录接口返回响应

 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginRespDTO {

    /**
     * 用户Token
     */
    private String token;

    /**
     * 用户名——支持邮箱登录后，前端需借此得知真实用户名用于展示与个人中心加载
     */
    private String username;
}
