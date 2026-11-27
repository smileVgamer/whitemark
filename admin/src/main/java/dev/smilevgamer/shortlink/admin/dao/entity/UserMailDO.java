package dev.smilevgamer.shortlink.admin.dao.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import dev.smilevgamer.shortlink.admin.common.database.BaseDO;
import lombok.Data;

/**
 * 用户邮箱映射持久层实体（邮箱全局唯一约束 + 邮箱→用户名解析）
 *

 */
@Data
@TableName("t_user_mail")
public class UserMailDO extends BaseDO {

    /**
     * id
     */
    private Long id;

    /**
     * 邮箱（ShardingSphere ENCRYPT 密文列，等值查询自动改写）
     */
    private String mail;

    /**
     * 用户名
     */
    private String username;
}
