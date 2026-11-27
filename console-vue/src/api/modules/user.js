import http from '../axios'
export default {
  // 注册（邮箱 + 验证码 + 用户名 + 密码）
  addUser(data) {
    return http({
      url: '/user',
      method: 'post',
      data
    })
  },
  // 编辑信息
  editUser(data) {
    return http({
      url: '/user',
      method: 'put',
      data
    })
  },
  // 登录（用户名或邮箱 + 密码）
  login(data) {
    return http({
      url: '/user/login',
      method: 'post',
      data
    })
  },
  // 登录（邮箱 + 验证码）
  loginByMailCode(data) {
    return http({
      url: '/user/login/mail-code',
      method: 'post',
      data
    })
  },
  // 退出登录（会话由 satoken 请求头标识，无需参数）
  logout() {
    return http({
      url: '/user/logout',
      method: 'delete'
    })
  },
  // 检查用户名是否可用
  hasUsername(data) {
    return http({
      url: '/user/has-username',
      method: 'get',
      params: data
    })
  },
  // 检查邮箱是否可用
  hasMail(data) {
    return http({
      url: '/user/has-mail',
      method: 'get',
      params: data
    })
  },
  // 发送邮箱验证码（注册 / 找回密码）
  sendCode(data) {
    return http({
      url: '/user/send-code',
      method: 'post',
      data
    })
  },
  // 忘记密码（邮箱 + 验证码 + 新密码）
  forgetPassword(data) {
    return http({
      url: '/user/forget-password',
      method: 'post',
      data
    })
  },
  // 根据用户名查找用户信息
  queryUserInfo(data) {
    return http({
      url: '/actual/user/' + data,
      method: 'get'
    })
  }
}
