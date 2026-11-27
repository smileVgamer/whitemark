package dev.smilevgamer.shortlink.admin.migration;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import dev.smilevgamer.shortlink.admin.dao.entity.UserDO;
import dev.smilevgamer.shortlink.admin.dao.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 存量明文密码 BCrypt 哈希化一次性迁移器
 *
 * <p>默认不装配，仅在启动参数携带 {@code --shortlink.migration.bcrypt.enabled=true} 时执行，
 * 执行完毕后正常重启应用即可。具备幂等性：已是 BCrypt 格式的密码自动跳过，可安全重复执行。
 *
 * <p>执行时机约束：迁移后旧登录逻辑（SQL 明文等值比对）会立即失效，生产环境必须
 * 与认证重构阶段 1 的新登录代码在同一上线窗口执行，不可单独提前执行。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "shortlink.migration.bcrypt", name = "enabled", havingValue = "true")
public class PasswordBcryptMigrationRunner implements ApplicationRunner {

    /**
     * BCrypt 哈希格式：$2a$/$2b$/$2y$ + 两位 cost + $ + 53 位 base64 字符，总长 60
     */
    private static final Pattern BCRYPT_PATTERN = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(ApplicationArguments args) {
        // 无分片键查询，ShardingSphere 全路由广播 t_user_0 ~ t_user_15，含已逻辑删除用户
        List<UserDO> users = userMapper.selectList(null);
        int migrated = 0;
        int skipped = 0;
        int abnormal = 0;
        for (UserDO user : users) {
            String username = user.getUsername();
            String password = user.getPassword();
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                abnormal++;
                log.warn("用户数据异常（用户名或密码为空），跳过迁移，请人工核查：id = {}, username = {}", user.getId(), username);
                continue;
            }
            if (isBcryptHash(password)) {
                skipped++;
                continue;
            }
            // 按分片键 username 精确路由；仅更新 password，避免触发 mail/phone 的加密列改写
            userMapper.update(null, Wrappers.<UserDO>lambdaUpdate()
                    .eq(UserDO::getUsername, username)
                    .set(UserDO::getPassword, bCryptPasswordEncoder.encode(password)));
            migrated++;
        }
        verify(users.size(), migrated, skipped, abnormal);
    }

    /**
     * 迁移后复核：非空密码行必须全部为 BCrypt 格式，否则中止启动暴露问题
     */
    private void verify(int total, int migrated, int skipped, int abnormal) {
        List<String> remainingPlaintextUsernames = userMapper.selectList(null).stream()
                .filter(user -> user.getPassword() != null && !user.getPassword().isBlank())
                .filter(user -> !isBcryptHash(user.getPassword()))
                .map(UserDO::getUsername)
                .toList();
        if (!remainingPlaintextUsernames.isEmpty()) {
            log.error("BCrypt 迁移复核未通过，以下用户仍为明文密码：{}", remainingPlaintextUsernames);
            throw new IllegalStateException("BCrypt password migration verification failed");
        }
        log.info("BCrypt 迁移完成：总数 = {}, 本次迁移 = {}, 已哈希跳过 = {}, 数据异常跳过 = {}", total, migrated, skipped, abnormal);
    }

    /**
     * 是否已是 BCrypt 哈希格式，幂等跳过的判定依据
     */
    static boolean isBcryptHash(String password) {
        return password != null && BCRYPT_PATTERN.matcher(password).matches();
    }
}
