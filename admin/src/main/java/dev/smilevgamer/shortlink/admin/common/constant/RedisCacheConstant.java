package dev.smilevgamer.shortlink.admin.common.constant;

/**
 * 短链接后管 Redis 缓存常量类
 */
public class RedisCacheConstant {

    /**
     * 用户注册分布式锁
     */
    public static final String LOCK_USER_REGISTER_KEY = "short-link:lock_user-register:";

    /**
     * 分组创建分布式锁
     */
    public static final String LOCK_GROUP_CREATE_KEY = "short-link:lock_group-create:%s";

    /**
     * 邮箱验证码缓存标识
     */
    public static final String MAIL_CODE_KEY = "short-link:mail:code:";

    /**
     * 邮箱验证码重发间隔标识
     */
    public static final String MAIL_CODE_LIMIT_KEY = "short-link:mail:limit:";

    /**
     * 邮箱验证码每日发送计数标识
     */
    public static final String MAIL_CODE_DAILY_KEY = "short-link:mail:daily:";

    /**
     * 邮箱验证码校验失败计数标识
     */
    public static final String MAIL_CODE_ATTEMPT_KEY = "short-link:mail:attempt:";
}
