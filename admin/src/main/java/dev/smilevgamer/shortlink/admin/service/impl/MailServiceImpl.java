package dev.smilevgamer.shortlink.admin.service.impl;

import cn.hutool.core.util.StrUtil;
import dev.smilevgamer.shortlink.admin.common.convention.exception.ClientException;
import dev.smilevgamer.shortlink.admin.service.MailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * 邮件接口实现层

 */
@Slf4j
@Service
public class MailServiceImpl implements MailService {

    private final JavaMailSender javaMailSender;
    private final String from;

    public MailServiceImpl(ObjectProvider<JavaMailSender> javaMailSenderProvider,
                           @Value("${spring.mail.username:}") String from) {
        // 未配置 spring.mail.host 时容器中没有 JavaMailSender，允许启动、发送时报错
        this.javaMailSender = javaMailSenderProvider.getIfAvailable();
        this.from = from;
    }

    @Override
    public void sendCode(String mail, String code) {
        if (javaMailSender == null || StrUtil.isBlank(from)) {
            throw new ClientException("邮件服务未配置，请联系管理员");
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(mail);
            message.setSubject("SaaS短链接系统-邮箱验证码");
            message.setText("您的验证码为：" + code + "，5 分钟内有效。如非本人操作请忽略本邮件。");
            javaMailSender.send(message);
        } catch (MailException ex) {
            log.error("发送邮箱验证码失败", ex);
            throw new ClientException("验证码邮件发送失败，请稍后重试");
        }
    }
}
