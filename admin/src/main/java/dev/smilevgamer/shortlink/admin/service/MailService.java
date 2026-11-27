package dev.smilevgamer.shortlink.admin.service;

/**
 * 邮件接口层

 */
public interface MailService {

    /**
     * 发送邮箱验证码
     *
     * @param mail 收件邮箱
     * @param code 验证码
     */
    void sendCode(String mail, String code);
}
