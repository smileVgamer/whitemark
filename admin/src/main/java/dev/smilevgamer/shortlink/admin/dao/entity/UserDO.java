package dev.smilevgamer.shortlink.admin.dao.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import dev.smilevgamer.shortlink.admin.common.database.BaseDO;
import lombok.Data;

/**
 * 用户持久层实体

 */
@Data
@TableName("t_user")
public class UserDO extends BaseDO {

    /**
     * id
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String mail;

    /**
     * 角色：0 普通用户，1 管理员
     */
    private Integer role;

    /**
     * 注销时间戳
     */
    private Long deletionTime;
}
