package dev.smilevgamer.shortlink.admin.migration;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import dev.smilevgamer.shortlink.admin.dao.entity.UserDO;
import dev.smilevgamer.shortlink.admin.dao.entity.UserMailDO;
import dev.smilevgamer.shortlink.admin.dao.mapper.UserMailMapper;
import dev.smilevgamer.shortlink.admin.dao.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 存量用户邮箱映射回填一次性迁移器
 *
 * <p>默认不装配，仅在启动参数携带 {@code --shortlink.migration.mail-index.enabled=true} 时执行，
 * 执行完毕后正常重启应用即可。具备幂等性：映射表已存在同用户名的记录自动跳过，可安全重复执行。
 *
 * <p>必须经应用层执行：t_user 的 mail 为 AES 密文，需 ShardingSphere 解密读取明文、加密写入映射表；
 * 裸 SQL 会把密文原样搬入映射表，导致应用层等值查询永远失配。
 * 同邮箱绑定多个用户名的历史脏数据将中止启动，需人工裁决后重跑。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "shortlink.migration.mail-index", name = "enabled", havingValue = "true")
public class MailIndexBackfillRunner implements ApplicationRunner {

    private final UserMapper userMapper;
    private final UserMailMapper userMailMapper;

    @Override
    public void run(ApplicationArguments args) {
        // 无分片键查询，ShardingSphere 全路由广播 t_user_0 ~ t_user_15 并解密 mail；含已逻辑删除用户，与 hasMail 不过滤 del_flag 的语义一致
        List<UserDO> users = userMapper.selectList(null);
        int inserted = 0;
        int skipped = 0;
        int abnormal = 0;
        List<String> conflicts = new ArrayList<>();
        for (UserDO user : users) {
            String username = user.getUsername();
            String mail = user.getMail();
            if (StrUtil.isBlank(username) || StrUtil.isBlank(mail)) {
                abnormal++;
                log.warn("用户数据异常（用户名或邮箱为空），跳过回填，请人工核查：id = {}, username = {}", user.getId(), username);
                continue;
            }
            UserMailDO existing = userMailMapper.selectOne(Wrappers.<UserMailDO>lambdaQuery()
                    .eq(UserMailDO::getMail, mail));
            if (existing != null) {
                if (!existing.getUsername().equals(username)) {
                    // 同邮箱绑定多个用户名：不论本轮回填先后还是历史残留，均为冲突，交由人工裁决
                    conflicts.add(mail + " -> " + username + "（该邮箱已绑定用户名 " + existing.getUsername() + "）");
                } else {
                    skipped++;
                }
                continue;
            }
            UserMailDO userMailDO = new UserMailDO();
            userMailDO.setMail(mail);
            userMailDO.setUsername(username);
            try {
                userMailMapper.insert(userMailDO);
                inserted++;
            } catch (DuplicateKeyException ex) {
                // uk 密文列兜底：极端并发或密文碰撞时中止，交由人工裁决
                conflicts.add(mail + " -> " + username + "（uk 冲突）");
            }
        }
        verify(users.size(), inserted, skipped, abnormal, conflicts);
    }

    /**
     * 回填后复核：存在冲突数据或映射表行数与预期不符时中止启动，暴露问题
     */
    private void verify(int total, int inserted, int skipped, int abnormal, List<String> conflicts) {
        if (!conflicts.isEmpty()) {
            log.error("邮箱映射回填存在同邮箱多账号冲突，请人工裁决后重跑：{}", conflicts);
            throw new IllegalStateException("Mail index migration conflict detected");
        }
        Long mappingCount = userMailMapper.selectCount(null);
        if (mappingCount == null || mappingCount != inserted + skipped) {
            log.error("邮箱映射回填复核未通过：映射表行数 {} 与预期 {} 不一致", mappingCount, inserted + skipped);
            throw new IllegalStateException("Mail index migration verification failed");
        }
        log.info("邮箱映射回填完成：用户总数 = {}, 本次新增 = {}, 已存在跳过 = {}, 数据异常跳过 = {}", total, inserted, skipped, abnormal);
    }
}
