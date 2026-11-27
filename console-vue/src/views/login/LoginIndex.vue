<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <aside class="brand-panel">
      <div class="brand-logo">
        <div class="logo-mark">
          <!-- 品牌标识：W 单字标（白色单色形态） -->
          <svg viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
            <path d="M3.9 6.8 L10 25.2 L16 13.2 L22 25.2 L28.1 6.8" stroke="currentColor" stroke-width="3.9"
              stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </div>
        <span class="logo-text">
          <span class="logo-name">白码短链</span>
          <span class="logo-en">whitemark</span>
        </span>
      </div>

      <!-- 插画场景（纯 CSS 绘制） -->
      <div class="brand-illustration">
        <div class="ill-scene">
          <div class="ill-square ill-square-dark"></div>
          <div class="ill-dots">
            <i v-for="n in 3" :key="n"></i>
          </div>
          <div class="ill-card ill-card-chart">
            <div class="chart-bar" v-for="(h, i) in [40, 62, 30, 78, 52]" :key="i" :style="{ height: h + '%' }"></div>
          </div>
          <div class="ill-card ill-card-main">
            <div class="ill-avatar">
              <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="2"/>
                <path d="M9 16c.8-1.6 2-2.4 3-2.4s2.2.8 3 2.4" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                <circle cx="9.5" cy="9.5" r="1.2" fill="currentColor"/>
                <circle cx="14.5" cy="9.5" r="1.2" fill="currentColor"/>
              </svg>
            </div>
            <div class="ill-lines">
              <i class="line line-lg"></i>
              <i class="line line-md"></i>
              <i class="line line-sm"></i>
            </div>
          </div>
          <div class="ill-card ill-card-doc">
            <i class="doc-line" v-for="n in 3" :key="n"></i>
          </div>
          <div class="ill-square ill-square-blue"></div>
          <div class="ill-bubble">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M21 11.5a8.5 8.5 0 0 1-8.5 8.5c-1.5 0-2.9-.4-4.1-1L3 20l1-5.4a8.5 8.5 0 1 1 17-3.1z" stroke="currentColor" stroke-width="2" stroke-linejoin="round"/>
            </svg>
          </div>
        </div>
      </div>

      <div class="brand-slogan">
        <h2>运营团队必备工具</h2>
        <p>致力于为运营推广人员打造高效的短链管理工具<br/>提升运营工作效率，让推广事半功倍</p>
      </div>
    </aside>

    <!-- 右侧登录区 -->
    <main class="auth-panel">
      <div class="auth-card">
        <Transition name="view-swap" mode="out-in">
          <!-- 登录视图 -->
          <div class="view view-login" v-if="viewMode === 'login'" key="login">
            <div class="view-header">
              <h2>账号登录</h2>
              <p>欢迎回来，请登录您的账号继续使用</p>
            </div>

            <div class="mode-switch">
              <el-radio-group v-model="loginMode">
                <el-radio-button label="password">密码登录</el-radio-button>
                <el-radio-button label="code">验证码登录</el-radio-button>
              </el-radio-group>
            </div>

            <!-- 密码登录 -->
            <el-form v-if="loginMode === 'password'" ref="loginFormRef1" :model="loginForm" :rules="loginFormRule" class="auth-form">
              <el-form-item prop="username">
                <el-input v-model="loginForm.username" placeholder="请输入用户名或邮箱" clearable>
                  <template v-slot:prefix>
                    <div class="input-icon">
                      <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </div>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item prop="password">
                <el-input v-model="loginForm.password" type="password" clearable placeholder="请输入密码" show-password>
                  <template v-slot:prefix>
                    <div class="input-icon">
                      <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        <circle cx="12" cy="16" r="1" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        <path d="M7 11V7C7 5.67392 7.52678 4.40215 8.46447 3.46447C9.40215 2.52678 10.6739 2 12 2C13.3261 2 14.5979 2.52678 15.5355 3.46447C16.4732 4.40215 17 5.67392 17 7V11" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </div>
                  </template>
                </el-input>
              </el-form-item>

              <div class="form-options">
                <el-checkbox class="remember-password" v-model="checked">记住密码</el-checkbox>
                <a href="javascript:;" class="forgot-password" @click.prevent="forgetVisible = true">忘记密码？</a>
              </div>

              <el-button :loading="loading" @keyup.enter="login(loginFormRef1)" type="primary" class="submit-btn" @click="login(loginFormRef1)">
                <span>登 录</span>
              </el-button>
            </el-form>

            <!-- 验证码登录 -->
            <el-form v-else ref="loginFormRef3" :model="mailLoginForm" :rules="mailLoginRule" class="auth-form">
              <el-form-item prop="mail">
                <el-input v-model="mailLoginForm.mail" placeholder="请输入注册邮箱" clearable>
                  <template v-slot:prefix>
                    <div class="input-icon">
                      <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M4 4H20C21.1 4 22 4.9 22 6V18C22 19.1 21.1 20 20 20H4C2.9 20 2 19.1 2 18V6C2 4.9 2.9 4 4 4Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        <polyline points="22,6 12,13 2,6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </div>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item prop="code">
                <div class="code-row">
                  <el-input v-model="mailLoginForm.code" placeholder="请输入邮箱验证码" maxlength="6" clearable>
                    <template v-slot:prefix>
                      <div class="input-icon">
                        <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                          <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        </svg>
                      </div>
                    </template>
                  </el-input>
                  <el-button class="send-code-btn" :disabled="loginCodeSeconds > 0 || loginCodeSending" @click="sendLoginCode">
                    {{ codeBtnText(loginCodeSeconds, loginCodeSending) }}
                  </el-button>
                </div>
              </el-form-item>

              <el-button :loading="loading" @keyup.enter="loginByCode(loginFormRef3)" type="primary" class="submit-btn" @click="loginByCode(loginFormRef3)">
                <span>登 录</span>
              </el-button>
            </el-form>
          </div>

          <!-- 注册视图 -->
          <div class="view view-register" v-else key="register">
            <div class="view-header">
              <h2>创建账号</h2>
              <p>注册后即可使用短链生成与管理功能</p>
            </div>

            <el-form ref="loginFormRef2" :model="addForm" class="auth-form" :rules="addFormRule">
              <el-form-item prop="mail">
                <el-input v-model="addForm.mail" placeholder="请输入邮箱" clearable>
                  <template v-slot:prefix>
                    <div class="input-icon">
                      <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M4 4H20C21.1 4 22 4.9 22 6V18C22 19.1 21.1 20 20 20H4C2.9 20 2 19.1 2 18V6C2 4.9 2.9 4 4 4Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        <polyline points="22,6 12,13 2,6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </div>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item prop="code">
                <div class="code-row">
                  <el-input v-model="addForm.code" placeholder="请输入邮箱验证码" maxlength="6" clearable>
                    <template v-slot:prefix>
                      <div class="input-icon">
                        <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                          <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        </svg>
                      </div>
                    </template>
                  </el-input>
                  <el-button class="send-code-btn" :disabled="registerSeconds > 0 || registerSending" @click="sendRegisterCode">
                    {{ codeBtnText(registerSeconds, registerSending) }}
                  </el-button>
                </div>
              </el-form-item>

              <el-form-item prop="username">
                <el-input v-model="addForm.username" placeholder="请输入用户名" clearable>
                  <template v-slot:prefix>
                    <div class="input-icon">
                      <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </div>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item prop="password">
                <el-input v-model="addForm.password" type="password" clearable placeholder="请输入密码（8-15位）" show-password>
                  <template v-slot:prefix>
                    <div class="input-icon">
                      <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        <circle cx="12" cy="16" r="1" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                        <path d="M7 11V7C7 5.67392 7.52678 4.40215 8.46447 3.46447C9.40215 2.52678 10.6739 2 12 2C13.3261 2 14.5979 2.52678 15.5355 3.46447C16.4732 4.40215 17 5.67392 17 7V11" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </div>
                  </template>
                </el-input>
              </el-form-item>

              <el-button :loading="loading" @keyup.enter="addUser(loginFormRef2)" type="primary" class="submit-btn" @click="addUser(loginFormRef2)">
                <span>注册并登录</span>
              </el-button>
            </el-form>
          </div>
        </Transition>

        <div class="card-footer">
          <span>{{ viewMode === 'login' ? '还没有账号？' : '已有账号？' }}</span>
          <a href="javascript:;" class="switch-link" @click="toggleView">
            {{ viewMode === 'login' ? '立即注册' : '去登录' }}
          </a>
        </div>
      </div>
    </main>

    <!-- 找回密码 -->
    <el-dialog v-model="forgetVisible" title="找回密码" width="440px" class="forget-dialog" :close-on-click-modal="false">
      <el-form ref="forgetFormRef" :model="forgetForm" :rules="forgetRule">
        <el-form-item prop="mail">
          <el-input v-model="forgetForm.mail" placeholder="请输入注册邮箱" clearable>
            <template v-slot:prefix>
              <div class="input-icon">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M4 4H20C21.1 4 22 4.9 22 6V18C22 19.1 21.1 20 20 20H4C2.9 20 2 19.1 2 18V6C2 4.9 2.9 4 4 4Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <polyline points="22,6 12,13 2,6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="code">
          <div class="code-row">
            <el-input v-model="forgetForm.code" placeholder="请输入邮箱验证码" maxlength="6" clearable>
              <template v-slot:prefix>
                <div class="input-icon">
                  <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </div>
              </template>
            </el-input>
            <el-button class="send-code-btn" :disabled="forgetSeconds > 0 || forgetSending" @click="sendForgetCode">
              {{ codeBtnText(forgetSeconds, forgetSending) }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="forgetForm.password" type="password" placeholder="请输入新密码（8-15位）" show-password clearable>
            <template v-slot:prefix>
              <div class="input-icon">
                <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <circle cx="12" cy="16" r="1" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <path d="M7 11V7C7 5.67392 7.52678 4.40215 8.46447 3.46447C9.40215 2.52678 10.6739 2 12 2C13.3261 2 14.5979 2.52678 15.5355 3.46447C16.4732 4.40215 17 5.67392 17 7V11" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="width: 100%" :loading="forgetLoading" @click="submitForget(forgetFormRef)">
            重置密码
          </el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { setToken, setUsername } from '@/core/auth.js'
import { ref, reactive, getCurrentInstance, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
const { proxy } = getCurrentInstance()
const API = proxy.$API
const loginFormRef1 = ref()
const loginFormRef2 = ref()
const forgetFormRef = ref()
const router = useRouter()
const loginForm = reactive({
  username: '',
  password: '',
})
const addForm = reactive({
  mail: '',
  code: '',
  username: '',
  password: ''
})
const forgetForm = reactive({
  mail: '',
  code: '',
  password: ''
})
const MAIL_PATTERN = /^([a-zA-Z0-9])(\w|-)+@[a-zA-Z0-9]+\.([a-zA-Z]{2,4})$/

const addFormRule = reactive({
  mail: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { pattern: MAIL_PATTERN, message: '请输入正确的邮箱号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入邮箱验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为 6 位数字', trigger: 'blur' }
  ],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, max: 15, message: '密码长度请在八位以上', trigger: 'blur' }
  ]
})
const forgetRule = reactive({
  mail: [
    { required: true, message: '请输入注册邮箱', trigger: 'blur' },
    { pattern: MAIL_PATTERN, message: '请输入正确的邮箱号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入邮箱验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为 6 位数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 8, max: 15, message: '密码长度请在八位以上', trigger: 'blur' }
  ]
})
const loginFormRule = reactive({
  username: [{ required: true, message: '请输入用户名或邮箱', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, max: 15, message: '密码长度请在八位以上', trigger: 'blur' }
  ],
})

// 登录方式：password 密码登录 / code 邮箱验证码登录
const loginMode = ref('password')
const loginFormRef3 = ref()
const mailLoginForm = reactive({
  mail: '',
  code: ''
})
const mailLoginRule = reactive({
  mail: [
    { required: true, message: '请输入注册邮箱', trigger: 'blur' },
    { pattern: MAIL_PATTERN, message: '请输入正确的邮箱号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入邮箱验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为 6 位数字', trigger: 'blur' }
  ]
})
// 保存登录态：satoken 与真实用户名（邮箱登录时用户名由后端返回）
const saveLoginState = (token, username) => {
  setToken(token)
  setUsername(username)
  localStorage.setItem('token', token)
  localStorage.setItem('username', username)
}

// 60 秒验证码重发倒计时；sending 用于请求期间锁定按钮，避免连点重复发送
const createCountdown = () => {
  const seconds = ref(0)
  const sending = ref(false)
  let timer = null
  const start = () => {
    seconds.value = 60
    if (timer) clearInterval(timer)
    timer = setInterval(() => {
      seconds.value--
      if (seconds.value <= 0) {
        clearInterval(timer)
        timer = null
      }
    }, 1000)
  }
  // 请求期间置 sending 拦截重复点击；后端对同一邮箱另有 60 秒重发限制
  const lock = async (task) => {
    if (sending.value) return
    sending.value = true
    try {
      await task()
    } finally {
      sending.value = false
    }
  }
  onBeforeUnmount(() => {
    if (timer) clearInterval(timer)
  })
  return { seconds, sending, start, lock }
}
const {
  seconds: registerSeconds, sending: registerSending,
  start: startRegisterCountdown, lock: lockRegisterSend
} = createCountdown()
const {
  seconds: forgetSeconds, sending: forgetSending,
  start: startForgetCountdown, lock: lockForgetSend
} = createCountdown()
const {
  seconds: loginCodeSeconds, sending: loginCodeSending,
  start: startLoginCodeCountdown, lock: lockLoginCodeSend
} = createCountdown()

// 验证码按钮文案：请求中 > 倒计时 > 默认
const codeBtnText = (seconds, sending) => {
  if (sending) return '发送中…'
  return seconds > 0 ? seconds + 's 后重发' : '发送验证码'
}

// 发送验证码：requireAvailable 为 true 要求邮箱未被注册（注册场景），false 要求邮箱已注册（登录 / 找回密码场景）
const sendCode = async (mail, requireAvailable, start, lock) => {
  if (!MAIL_PATTERN.test(mail)) {
    ElMessage.warning('请先输入正确的邮箱')
    return
  }
  await lock(async () => {
    try {
      const res = await API.user.hasMail({ mail })
      const available = res?.data?.data === true
      if (requireAvailable ? !available : available) {
        ElMessage.warning(requireAvailable ? '该邮箱已被注册' : '该邮箱未注册')
        return
      }
      const sendRes = await API.user.sendCode({ mail })
      if (sendRes?.data?.code === '0') {
        start()
        ElMessage.success('验证码已发送，请查收邮箱')
      } else {
        ElMessage.warning(sendRes?.data?.message || '验证码发送失败')
      }
    } catch (e) {
      ElMessage.error('验证码发送失败，请稍后重试')
    }
  })
}
const sendRegisterCode = () => sendCode(addForm.mail, true, startRegisterCountdown, lockRegisterSend)
const sendForgetCode = () => sendCode(forgetForm.mail, false, startForgetCountdown, lockForgetSend)
// 登录验证码：要求邮箱已注册（requireAvailable = false）
const sendLoginCode = () => sendCode(mailLoginForm.mail, false, startLoginCodeCountdown, lockLoginCodeSend)

// 注册
const addUser = (formEl) => {
  if (!formEl) return
  formEl.validate(async (valid) => {
    if (valid) {
      // 检测用户名是否已经存在
      const res1 = await API.user.hasUsername({ username: addForm.username })
      if (res1?.data?.data !== true) {
        ElMessage.warning('用户名已存在！')
        return
      }
      const res2 = await API.user.addUser(addForm)
      if (res2?.data?.code !== '0') {
        ElMessage.warning(res2?.data?.message || '注册失败')
        return
      }
      // 注册成功后自动登录
      const res3 = await API.user.login({ username: addForm.username, password: addForm.password })
      const { token, username } = res3?.data?.data || {}
      if (token) {
        saveLoginState(token, username || addForm.username)
      }
      ElMessage.success('注册登录成功！')
      router.push('/home')
    } else {
      return false
    }
  })
}

// 登录
const login = (formEl) => {
  if (!formEl) return
  formEl.validate(async (valid) => {
    if (valid) {
      const res1 = await API.user.login(loginForm)
      if (res1.data.code === '0') {
        const { token, username } = res1?.data?.data || {}
        // 将 satoken 与真实用户名保存到 cookies 和 localStorage 中
        if (token) {
          saveLoginState(token, username || loginForm.username)
        }
        ElMessage.success('登录成功！')
        router.push('/home')
      } else if (res1.data.message === '用户不存在') {
        ElMessage.error('请输入正确的账号密码!')
      }
    } else {
      return false
    }
  })
}

// 邮箱验证码登录
const loginByCode = (formEl) => {
  if (!formEl) return
  formEl.validate(async (valid) => {
    if (valid) {
      const res = await API.user.loginByMailCode(mailLoginForm)
      if (res?.data?.code === '0') {
        const { token, username } = res?.data?.data || {}
        if (token) {
          saveLoginState(token, username)
        }
        ElMessage.success('登录成功！')
        router.push('/home')
      } else {
        ElMessage.warning(res?.data?.message || '登录失败')
      }
    } else {
      return false
    }
  })
}

// 找回密码
const forgetVisible = ref(false)
const forgetLoading = ref(false)
const submitForget = (formEl) => {
  if (!formEl) return
  formEl.validate(async (valid) => {
    if (valid) {
      forgetLoading.value = true
      try {
        const res = await API.user.forgetPassword(forgetForm)
        if (res?.data?.code === '0') {
          ElMessage.success('密码重置成功，请使用新密码登录！')
          forgetVisible.value = false
          forgetForm.mail = ''
          forgetForm.code = ''
          forgetForm.password = ''
        } else {
          ElMessage.warning(res?.data?.message || '密码重置失败')
        }
      } finally {
        forgetLoading.value = false
      }
    } else {
      return false
    }
  })
}

const loading = ref(false)
// 是否记住密码
const checked = ref(true)

// 展示登录还是展示注册（卡片内视图切换）
const viewMode = ref('login')
const toggleView = () => {
  if (viewMode.value === 'login') {
    const domain = window.location.host
    if (domain === 'shortlink.magestack.cn' || domain === 'shortlink.nageoffer.com') {
      ElMessage.warning('演示环境暂不支持注册')
      return
    }
    viewMode.value = 'register'
  } else {
    viewMode.value = 'login'
  }
}
</script>

<style lang="less" scoped>
// 品牌色映射到全局主题 CSS 变量：登录页跟随主色候选实时联动（dev 切换器切换时同步变色）
@brand-600: var(--el-color-primary-dark-2);
@brand-500: var(--el-color-primary);
@brand-400: var(--el-color-primary-light-3);
@brand-100: var(--el-color-primary-light-9);
@brand-50: var(--brand-50);
@ink: #1d2129;
@ink-2: #4e5969;
@ink-3: #86909c;

.login-page {
  display: flex;
  width: 100vw;
  min-height: 100vh;
  background: #f7f8fa;
}

// ==================== 左侧品牌区 ====================
.brand-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  flex: 1 1 50%;
  max-width: 50%;
  padding: 40px 56px;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(165deg, #7da6ff 0%, #5b8dff 40%, @brand-500 100%);
}

.brand-logo {
  display: flex;
  align-items: center;
  gap: 12px;
  z-index: 2;

  .logo-mark {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 38px;
    height: 38px;
    border-radius: var(--radius-medium);
    background: rgba(255, 255, 255, 0.18);
    backdrop-filter: blur(4px);

    svg {
      width: 26px;
      height: 26px;
      color: #fff;
    }
  }

  .logo-text {
    display: flex;
    flex-direction: column;
    line-height: 1.3;

    .logo-name {
      font-size: 17px;
      font-weight: 700;
      letter-spacing: 1px;
      color: #fff;
    }

    .logo-en {
      font-size: 11px;
      font-weight: 500;
      letter-spacing: 0.5px;
      color: rgba(255, 255, 255, 0.72);
    }
  }
}

// 插画场景
.brand-illustration {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
}

.ill-scene {
  position: relative;
  width: 380px;
  height: 300px;
}

.ill-square {
  position: absolute;
  border-radius: 14px;

  &-dark {
    top: 8px;
    left: 36px;
    width: 88px;
    height: 88px;
    background: #5c6b7f;
    opacity: 0.9;
    animation: floatY 5s var(--ease-in-out) infinite;
  }

  &-blue {
    bottom: 42px;
    right: 44px;
    width: 52px;
    height: 52px;
    background: rgba(255, 255, 255, 0.35);
    animation: floatY 6s var(--ease-in-out) infinite 1s;
  }
}

.ill-dots {
  position: absolute;
  top: 4px;
  left: 148px;
  display: flex;
  gap: 6px;

  i {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.75);
  }
}

.ill-card {
  position: absolute;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 16px 40px rgba(23, 53, 133, 0.22);
}

.ill-card-main {
  display: flex;
  align-items: center;
  gap: 14px;
  top: 50%;
  left: 50%;
  width: 190px;
  height: 130px;
  padding: 20px;
  transform: translate(-50%, -50%);
  animation: floatY 6s var(--ease-in-out) infinite;

  .ill-avatar {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    width: 52px;
    height: 52px;
    border-radius: 50%;
    background: @brand-100;
    color: @brand-500;

    svg {
      width: 32px;
      height: 32px;
    }
  }

  .ill-lines {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 9px;

    .line {
      height: 8px;
      border-radius: 4px;
      background: #e5eaf3;

      &.line-lg { width: 100%; background: @brand-400; }
      &.line-md { width: 78%; }
      &.line-sm { width: 52%; }
    }
  }
}

.ill-card-chart {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  top: 0;
  right: 28px;
  width: 140px;
  height: 96px;
  padding: 14px;
  animation: floatY 5.5s var(--ease-in-out) infinite 0.6s;

  .chart-bar {
    width: 12px;
    border-radius: 3px;
    background: @brand-400;

    &:nth-child(even) {
      background: @brand-100;
    }
  }
}

.ill-card-doc {
  right: 6px;
  bottom: 10px;
  width: 96px;
  height: 116px;
  padding: 16px;
  animation: floatY 6.5s var(--ease-in-out) infinite 0.3s;

  .doc-line {
    display: block;
    height: 8px;
    margin-bottom: 12px;
    border-radius: 4px;
    background: #e5eaf3;

    &:nth-child(1) { width: 90%; background: #ffb9a3; }
    &:nth-child(2) { width: 70%; }
    &:nth-child(3) { width: 55%; }
  }
}

.ill-bubble {
  position: absolute;
  bottom: 60px;
  left: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 18px 18px 18px 4px;
  background: #ffb59e;
  color: #fff;
  box-shadow: 0 12px 28px rgba(210, 92, 43, 0.28);
  animation: floatY 5.2s var(--ease-in-out) infinite 1.4s;

  svg {
    width: 26px;
    height: 26px;
  }
}

.brand-slogan {
  position: relative;
  z-index: 2;

  h2 {
    margin-bottom: 12px;
    font-size: 30px;
    font-weight: 700;
    letter-spacing: 2px;
  }

  p {
    font-size: 14px;
    line-height: 1.9;
    color: rgba(255, 255, 255, 0.85);
  }
}

@keyframes floatY {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

// ==================== 右侧登录区 ====================
.auth-panel {
  position: relative;
  display: flex;
  flex: 1 1 50%;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
  overflow-y: auto;
}

.auth-card {
  width: 100%;
  max-width: 420px;
  padding: 44px 40px 32px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 12px 48px rgba(31, 56, 120, 0.08);
  // 延迟等品牌区先入场，形成左右交汇的编排感；backwards 防止延迟期间闪现
  animation: cardAppear 0.6s var(--ease-out, ease-out) 0.22s backwards;
}

// ==================== P3 入场编排 ====================
// 品牌区子元素错峰滑入（logo → 插画 → 标语），表单卡从右侧汇入
.brand-logo {
  animation: brand-in 0.6s var(--ease-spring) backwards;
}

.brand-illustration {
  animation: brand-in 0.65s var(--ease-spring) 0.14s backwards;
}

.brand-slogan {
  animation: brand-in 0.6s var(--ease-spring) 0.28s backwards;
}

.auth-panel {
  animation: auth-in 0.6s var(--ease-spring) backwards;
}

@keyframes brand-in {
  from {
    opacity: 0;
    transform: translateX(-28px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes auth-in {
  from {
    opacity: 0;
    transform: translateX(28px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes cardAppear {
  from {
    opacity: 0;
    transform: translateY(24px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.view-header {
  margin-bottom: 28px;
  text-align: center;

  h2 {
    margin-bottom: 8px;
    font-size: 26px;
    font-weight: 700;
    color: @ink;
    letter-spacing: 1px;
  }

  p {
    font-size: 14px;
    color: @ink-3;
  }
}

// 登录方式切换
.mode-switch {
  display: flex;
  justify-content: center;
  margin-bottom: 26px;

  :deep(.el-radio-group) {
    display: flex;
    padding: 4px;
    background: @brand-50;
    border-radius: var(--radius-medium);
  }

  :deep(.el-radio-button__inner) {
    width: 130px;
    padding: 9px 0;
    font-size: 14px;
    color: @ink-2;
    background: transparent;
    border: none;
    border-radius: var(--radius-medium) !important;
    box-shadow: none !important;
    transition: all var(--animation-normal) var(--ease-out);
  }

  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    color: @brand-500;
    background: #fff;
    font-weight: 600;
    box-shadow: 0 2px 8px rgba(61, 109, 255, 0.18) !important;
  }
}

// 表单
.auth-form {
  :deep(.el-form-item) {
    margin-bottom: 20px;
  }

  :deep(.el-input__wrapper) {
    padding: 2px 14px;
    border-radius: var(--radius-medium);
    background: #f7f8fa;
    box-shadow: 0 0 0 1px transparent inset;
    transition: all var(--animation-normal) var(--ease-out);

    &:hover {
      background: #f2f4f8;
      box-shadow: 0 0 0 1px var(--el-color-primary-light-7) inset;
    }

    &.is-focus {
      background: #fff;
      box-shadow: 0 0 0 1.5px var(--el-color-primary) inset;
    }
  }

  :deep(.el-input__inner) {
    height: 42px;
    color: @ink;
  }

  :deep(.el-input__inner::placeholder) {
    color: @ink-3;
  }
}

.input-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  color: @ink-3;

  svg {
    width: 17px;
    height: 17px;
  }

  .el-input__wrapper.is-focus & {
    color: var(--el-color-primary);
  }
}

// 记住密码 / 忘记密码
.form-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;

  .remember-password {
    color: @ink-2;

    :deep(.el-checkbox__inner) {
      border-radius: 4px;
    }
  }

  .forgot-password {
    font-size: 14px;
    color: var(--el-color-primary);
    text-decoration: none;
    transition: opacity var(--animation-fast) var(--ease-out);

    &:hover {
      opacity: 0.75;
    }
  }
}

// 提交按钮
.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 6px;
  border: none;
  border-radius: var(--radius-medium);
  transition: all var(--animation-normal) var(--ease-out);

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 8px 20px rgba(61, 109, 255, 0.35);
  }

  &:active {
    transform: translateY(0);
  }
}

// 验证码输入行
.code-row {
  display: flex;
  gap: 10px;
  width: 100%;

  .el-input {
    flex: 1;
  }

  .send-code-btn {
    flex-shrink: 0;
    // 最小宽度固定：三种文案（发送验证码 / 发送中… / 60s 后重发）等宽，避免请求期间按钮抖动
    min-width: 95px;
    height: 46px;
    color: var(--el-color-primary);
    font-size: 13px;
    background: @brand-100;
    border: none;
    border-radius: var(--radius-medium);
    transition: all var(--animation-normal) var(--ease-out);

    &:hover {
      background: var(--el-color-primary-light-8);
    }

    &:disabled {
      color: @ink-3;
      background: #f2f3f5;
    }
  }
}

// 卡片底部切换
.card-footer {
  margin-top: 24px;
  padding-top: 20px;
  font-size: 14px;
  color: @ink-3;
  text-align: center;
  border-top: 1px solid #f0f2f5;

  .switch-link {
    margin-left: 4px;
    color: var(--el-color-primary);
    font-weight: 600;
    text-decoration: none;

    &:hover {
      opacity: 0.75;
    }
  }
}

// 登录 / 注册视图切换动画
.view-swap-enter-active,
.view-swap-leave-active {
  transition: opacity var(--animation-normal) var(--ease-out), transform var(--animation-normal) var(--ease-out);
}

.view-swap-enter-from {
  opacity: 0;
  transform: translateX(16px);
}

.view-swap-leave-to {
  opacity: 0;
  transform: translateX(-16px);
}

// ==================== 找回密码弹窗 ====================
:deep(.forget-dialog) {
  .el-dialog {
    border-radius: 16px;

    .el-dialog__title {
      font-weight: 600;
      color: @ink;
    }
  }

  .el-input__wrapper {
    padding: 2px 14px;
    border-radius: var(--radius-medium);
    background: #f7f8fa;
    box-shadow: 0 0 0 1px transparent inset;
    transition: all var(--animation-normal) var(--ease-out);

    &.is-focus {
      background: #fff;
      box-shadow: 0 0 0 1.5px var(--el-color-primary) inset;
    }
  }

  .el-input__inner {
    height: 42px;
  }

  .el-button--primary {
    height: 42px;
    border-radius: var(--radius-medium);
  }
}

// ==================== 响应式设计 ====================
@media (max-width: 992px) {
  .brand-panel {
    display: none;
  }

  .auth-panel {
    flex: 1 1 100%;
    background:
      radial-gradient(1200px 500px at 20% -10%, rgba(93, 141, 255, 0.18), transparent 60%),
      radial-gradient(900px 500px at 110% 110%, rgba(93, 141, 255, 0.14), transparent 60%),
      #f7f8fa;
  }
}

@media (max-width: 480px) {
  .auth-panel {
    padding: 24px 16px;
  }

  .auth-card {
    max-width: 100%;
    padding: 32px 22px 24px;
    border-radius: 16px;
    box-shadow: 0 8px 32px rgba(31, 56, 120, 0.06);
  }

  .view-header h2 {
    font-size: 22px;
  }

  .mode-switch :deep(.el-radio-button__inner) {
    width: 108px;
  }

  .code-row .send-code-btn {
    width: 110px;
    padding: 0;
  }
}
</style>
