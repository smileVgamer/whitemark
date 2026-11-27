package dev.smilevgamer.shortlink.admin.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import dev.smilevgamer.shortlink.admin.common.biz.user.UserContext;
import dev.smilevgamer.shortlink.admin.common.convention.exception.ClientException;
import dev.smilevgamer.shortlink.admin.common.convention.exception.ServiceException;
import dev.smilevgamer.shortlink.admin.common.enums.UserErrorCodeEnum;
import dev.smilevgamer.shortlink.admin.dao.entity.UserDO;
import dev.smilevgamer.shortlink.admin.dao.entity.UserMailDO;
import dev.smilevgamer.shortlink.admin.dao.mapper.UserMailMapper;
import dev.smilevgamer.shortlink.admin.dao.mapper.UserMapper;
import dev.smilevgamer.shortlink.admin.dto.req.UserForgetPasswordReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserLoginReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserMailLoginReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserRegisterReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserUpdateReqDTO;
import dev.smilevgamer.shortlink.admin.dto.resp.UserLoginRespDTO;
import dev.smilevgamer.shortlink.admin.dto.resp.UserRespDTO;
import dev.smilevgamer.shortlink.admin.service.GroupService;
import dev.smilevgamer.shortlink.admin.service.MailService;
import dev.smilevgamer.shortlink.admin.service.UserService;
import dev.smilevgamer.shortlink.admin.toolkit.RandomGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static dev.smilevgamer.shortlink.admin.common.constant.RedisCacheConstant.LOCK_USER_REGISTER_KEY;
import static dev.smilevgamer.shortlink.admin.common.constant.RedisCacheConstant.MAIL_CODE_ATTEMPT_KEY;
import static dev.smilevgamer.shortlink.admin.common.constant.RedisCacheConstant.MAIL_CODE_DAILY_KEY;
import static dev.smilevgamer.shortlink.admin.common.constant.RedisCacheConstant.MAIL_CODE_KEY;
import static dev.smilevgamer.shortlink.admin.common.constant.RedisCacheConstant.MAIL_CODE_LIMIT_KEY;
import static dev.smilevgamer.shortlink.admin.common.enums.UserErrorCodeEnum.USER_EXIST;
import static dev.smilevgamer.shortlink.admin.common.enums.UserErrorCodeEnum.USER_NAME_EXIST;
import static dev.smilevgamer.shortlink.admin.common.enums.UserErrorCodeEnum.USER_SAVE_ERROR;

/**
 * 用户接口实现层

 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {

    /**
     * 邮箱验证码有效期（分钟）
     */
    private static final long MAIL_CODE_TTL_MINUTES = 5L;

    /**
     * 邮箱验证码重发间隔（秒）
     */
    private static final long MAIL_CODE_RESEND_INTERVAL_SECONDS = 60L;

    /**
     * 邮箱验证码每日发送上限
     */
    private static final long MAIL_CODE_DAILY_LIMIT = 10L;

    /**
     * 邮箱验证码校验失败上限：同一验证码连续错 5 次即作废，防 6 位数字验证码被暴力枚举
     */
    private static final long MAIL_CODE_MAX_ATTEMPTS = 5L;

    private final RBloomFilter<String> userRegisterCachePenetrationBloomFilter;
    private final RedissonClient redissonClient;
    private final StringRedisTemplate stringRedisTemplate;
    private final GroupService groupService;
    private final MailService mailService;
    private final UserMailMapper userMailMapper;
    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

    @Override
    public UserRespDTO getUserByUsername(String username) {
        LambdaQueryWrapper<UserDO> queryWrapper = Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getUsername, username);
        UserDO userDO = baseMapper.selectOne(queryWrapper);
        if (userDO == null) {
            throw new ServiceException(UserErrorCodeEnum.USER_NULL);
        }
        UserRespDTO result = new UserRespDTO();
        BeanUtils.copyProperties(userDO, result);
        return result;
    }

    @Override
    public Boolean hasUsername(String username) {
        return !userRegisterCachePenetrationBloomFilter.contains(username);
    }

    @Override
    public Boolean hasMail(String mail) {
        // 邮箱映射表单表精确查询，替代对 t_user 16 分表的广播计数
        Long count = userMailMapper.selectCount(Wrappers.lambdaQuery(UserMailDO.class)
                .eq(UserMailDO::getMail, mail));
        return count == null || count == 0;
    }

    @Override
    public void sendCode(String mail) {
        if (StrUtil.isBlank(mail) || !mail.contains("@")) {
            throw new ClientException("邮箱格式错误");
        }
        Boolean firstSend = stringRedisTemplate.opsForValue()
                .setIfAbsent(MAIL_CODE_LIMIT_KEY + mail, "1", MAIL_CODE_RESEND_INTERVAL_SECONDS, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(firstSend)) {
            throw new ClientException("验证码发送过于频繁，请稍后再试");
        }
        Long dailyCount = stringRedisTemplate.opsForValue().increment(MAIL_CODE_DAILY_KEY + mail);
        if (dailyCount != null && dailyCount == 1L) {
            stringRedisTemplate.expire(MAIL_CODE_DAILY_KEY + mail, 1, TimeUnit.DAYS);
        }
        if (dailyCount != null && dailyCount > MAIL_CODE_DAILY_LIMIT) {
            throw new ClientException("今日验证码发送次数已达上限");
        }
        String code = RandomGenerator.generateRandomNumber(6);
        stringRedisTemplate.opsForValue().set(MAIL_CODE_KEY + mail, code, MAIL_CODE_TTL_MINUTES, TimeUnit.MINUTES);
        // 新验证码签发即清空上一轮的校验失败计数
        stringRedisTemplate.delete(MAIL_CODE_ATTEMPT_KEY + mail);
        mailService.sendCode(mail, code);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void register(UserRegisterReqDTO requestParam) {
        checkMailCode(requestParam.getMail(), requestParam.getCode());
        if (!hasUsername(requestParam.getUsername())) {
            throw new ClientException(USER_NAME_EXIST);
        }
        if (!hasMail(requestParam.getMail())) {
            throw new ClientException("邮箱已存在");
        }
        RLock usernameLock = redissonClient.getLock(LOCK_USER_REGISTER_KEY + requestParam.getUsername());
        RLock mailLock = redissonClient.getLock(LOCK_USER_REGISTER_KEY + "mail:" + requestParam.getMail());
        if (!usernameLock.tryLock()) {
            throw new ClientException(USER_NAME_EXIST);
        }
        try {
            if (!mailLock.tryLock()) {
                throw new ClientException("邮箱已存在");
            }
            try {
                // 邮箱映射占坑：先于用户插入，uk 密文列冲突报"邮箱已存在"；与用户插入同处本地事务，失败整体回滚
                UserMailDO insertUserMailDO = new UserMailDO();
                insertUserMailDO.setMail(requestParam.getMail());
                insertUserMailDO.setUsername(requestParam.getUsername());
                try {
                    userMailMapper.insert(insertUserMailDO);
                } catch (DuplicateKeyException ex) {
                    throw new ClientException("邮箱已存在");
                }
                UserDO insertUserDO = BeanUtil.toBean(requestParam, UserDO.class);
                insertUserDO.setPassword(bCryptPasswordEncoder.encode(requestParam.getPassword()));
                int inserted = baseMapper.insert(insertUserDO);
                if (inserted < 1) {
                    throw new ClientException(USER_SAVE_ERROR);
                }
                groupService.saveGroup(requestParam.getUsername(), "默认分组");
                userRegisterCachePenetrationBloomFilter.add(requestParam.getUsername());
            } finally {
                mailLock.unlock();
            }
        } catch (DuplicateKeyException ex) {
            throw new ClientException(USER_EXIST);
        } finally {
            usernameLock.unlock();
        }
        stringRedisTemplate.delete(MAIL_CODE_KEY + requestParam.getMail());
    }

    @Override
    public void forgetPassword(UserForgetPasswordReqDTO requestParam) {
        checkMailCode(requestParam.getMail(), requestParam.getCode());
        LambdaQueryWrapper<UserDO> queryWrapper = Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getMail, requestParam.getMail())
                .eq(UserDO::getDelFlag, 0);
        UserDO userDO = baseMapper.selectOne(queryWrapper);
        if (userDO == null) {
            throw new ClientException("用户不存在");
        }
        LambdaUpdateWrapper<UserDO> updateWrapper = Wrappers.lambdaUpdate(UserDO.class)
                .eq(UserDO::getUsername, userDO.getUsername())
                .set(UserDO::getPassword, bCryptPasswordEncoder.encode(requestParam.getPassword()));
        baseMapper.update(null, updateWrapper);
        stringRedisTemplate.delete(MAIL_CODE_KEY + requestParam.getMail());
        // 重置密码后踢出该用户全部会话
        StpUtil.logout(userDO.getUsername());
    }

    @Override
    public void update(UserUpdateReqDTO requestParam) {
        if (!Objects.equals(requestParam.getUsername(), UserContext.getUsername())) {
            throw new ClientException("当前登录用户修改请求异常");
        }
        LambdaUpdateWrapper<UserDO> updateWrapper = Wrappers.lambdaUpdate(UserDO.class)
                .eq(UserDO::getUsername, requestParam.getUsername());
        baseMapper.update(BeanUtil.toBean(requestParam, UserDO.class), updateWrapper);
    }

    @Override
    public UserLoginRespDTO login(UserLoginReqDTO requestParam) {
        if (StrUtil.isBlank(requestParam.getUsername()) || StrUtil.isBlank(requestParam.getPassword())) {
            throw new ClientException("用户不存在");
        }
        LambdaQueryWrapper<UserDO> queryWrapper = Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getDelFlag, 0);
        // 登录标识含 @ 视为邮箱登录：映射表解析用户名后按分片键精确路由；映射缺失回退广播查询（漂移探测）
        if (requestParam.getUsername().contains("@")) {
            String mail = requestParam.getUsername();
            UserMailDO userMailDO = userMailMapper.selectOne(Wrappers.lambdaQuery(UserMailDO.class)
                    .eq(UserMailDO::getMail, mail));
            if (userMailDO != null) {
                queryWrapper.eq(UserDO::getUsername, userMailDO.getUsername());
            } else {
                log.warn("邮箱映射缺失，回退广播查询，重跑邮箱回填迁移器修复：mail = {}", mail);
                queryWrapper.eq(UserDO::getMail, mail);
            }
        } else {
            queryWrapper.eq(UserDO::getUsername, requestParam.getUsername());
        }
        UserDO userDO = baseMapper.selectOne(queryWrapper);
        // 用户不存在与密码错误返回同一文案，避免账号探测
        if (userDO == null || !bCryptPasswordEncoder.matches(requestParam.getPassword(), userDO.getPassword())) {
            throw new ClientException("用户不存在");
        }
        return new UserLoginRespDTO(issueToken(userDO.getUsername()), userDO.getUsername());
    }

    @Override
    public UserLoginRespDTO loginByMailCode(UserMailLoginReqDTO requestParam) {
        // 先校验验证码再解析用户：未持有正确验证码的请求无法探测邮箱是否注册
        checkMailCode(requestParam.getMail(), requestParam.getCode());
        UserMailDO userMailDO = userMailMapper.selectOne(Wrappers.lambdaQuery(UserMailDO.class)
                .eq(UserMailDO::getMail, requestParam.getMail()));
        if (userMailDO == null) {
            throw new ClientException("用户不存在");
        }
        UserDO userDO = baseMapper.selectOne(Wrappers.lambdaQuery(UserDO.class)
                .eq(UserDO::getUsername, userMailDO.getUsername())
                .eq(UserDO::getDelFlag, 0));
        if (userDO == null) {
            throw new ClientException("用户不存在");
        }
        // 验证码单次有效：登录成功即作废
        stringRedisTemplate.delete(MAIL_CODE_KEY + requestParam.getMail());
        return new UserLoginRespDTO(issueToken(userDO.getUsername()), userDO.getUsername());
    }

    @Override
    public Boolean checkLogin() {
        return StpUtil.isLogin();
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    /**
     * 签发 Sa-Token 会话并返回 token 值
     */
    String issueToken(String username) {
        StpUtil.login(username);
        return StpUtil.getTokenValue();
    }

    /**
     * 校验邮箱验证码，未通过直接抛出业务异常
     *
     * <p>内置暴力枚举防护：校验失败即累计计数（与验证码同 5 分钟过期），同一邮箱连续失败
     * 达上限后验证码立即作废，需重新发送获取新验证码。
     */
    private void checkMailCode(String mail, String code) {
        String cacheCode = stringRedisTemplate.opsForValue().get(MAIL_CODE_KEY + mail);
        if (StrUtil.isBlank(cacheCode) || !cacheCode.equals(code)) {
            Long attempts = stringRedisTemplate.opsForValue().increment(MAIL_CODE_ATTEMPT_KEY + mail);
            if (attempts != null && attempts == 1L) {
                stringRedisTemplate.expire(MAIL_CODE_ATTEMPT_KEY + mail, MAIL_CODE_TTL_MINUTES, TimeUnit.MINUTES);
            }
            if (attempts != null && attempts >= MAIL_CODE_MAX_ATTEMPTS) {
                stringRedisTemplate.delete(MAIL_CODE_KEY + mail);
            }
            throw new ClientException("验证码错误或已过期");
        }
        // 校验通过即清空失败计数，避免影响下一轮验证码
        stringRedisTemplate.delete(MAIL_CODE_ATTEMPT_KEY + mail);
    }
}
