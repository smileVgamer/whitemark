package dev.smilevgamer.shortlink.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import dev.smilevgamer.shortlink.admin.dao.entity.UserDO;
import dev.smilevgamer.shortlink.admin.dto.req.UserForgetPasswordReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserLoginReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserMailLoginReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserRegisterReqDTO;
import dev.smilevgamer.shortlink.admin.dto.req.UserUpdateReqDTO;
import dev.smilevgamer.shortlink.admin.dto.resp.UserLoginRespDTO;
import dev.smilevgamer.shortlink.admin.dto.resp.UserRespDTO;

/**
 * 用户接口层

 */
public interface UserService extends IService<UserDO> {

    /**
     * 根据用户名查询用户信息
     *
     * @param username 用户名
     * @return 用户返回实体
     */
    UserRespDTO getUserByUsername(String username);

    /**
     * 查询用户名是否可用
     *
     * @param username 用户名
     * @return 用户名可用返回 True，不可用返回 False
     */
    Boolean hasUsername(String username);

    /**
     * 查询邮箱是否可用
     *
     * @param mail 邮箱
     * @return 邮箱可用返回 True，不可用返回 False
     */
    Boolean hasMail(String mail);

    /**
     * 发送邮箱验证码
     *
     * @param mail 收件邮箱
     */
    void sendCode(String mail);

    /**
     * 注册用户（邮箱 + 验证码 + 用户名 + 密码）
     *
     * @param requestParam 注册用户请求参数
     */
    void register(UserRegisterReqDTO requestParam);

    /**
     * 忘记密码（邮箱验证码重置）
     *
     * @param requestParam 忘记密码请求参数
     */
    void forgetPassword(UserForgetPasswordReqDTO requestParam);

    /**
     * 根据用户名修改用户基本信息
     *
     * @param requestParam 修改用户请求参数
     */
    void update(UserUpdateReqDTO requestParam);

    /**
     * 用户登录（用户名或邮箱 + 密码），签发 Sa-Token
     *
     * @param requestParam 用户登录请求参数
     * @return 用户登录返回参数 Token
     */
    UserLoginRespDTO login(UserLoginReqDTO requestParam);

    /**
     * 用户登录（邮箱 + 验证码），签发 Sa-Token
     *
     * @param requestParam 邮箱验证码登录请求参数
     * @return 用户登录返回参数 Token
     */
    UserLoginRespDTO loginByMailCode(UserMailLoginReqDTO requestParam);

    /**
     * 检查当前请求是否登录
     *
     * @return 是否登录标识
     */
    Boolean checkLogin();

    /**
     * 退出登录
     */
    void logout();
}
