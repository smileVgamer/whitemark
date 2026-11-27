<template>
  <div class="not-found">
    <div class="not-found-box">
      <div class="error-code">404</div>
      <div class="error-title">页面不存在</div>
      <div class="error-desc">抱歉，您访问的页面不存在或已被移除</div>
      <div class="error-actions">
        <el-button type="primary" @click="toHome">返回首页</el-button>
        <el-button @click="toLogin">去登录</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
// 返回控制台首页
const toHome = () => {
  router.push('/home')
}
// 前往登录页
const toLogin = () => {
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.not-found {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background: linear-gradient(135deg, var(--bg-primary), var(--bg-secondary));

  .not-found-box {
    text-align: center;

    .error-code {
      font-size: 96px;
      font-weight: 700;
      line-height: 1;
      color: var(--el-color-primary);
    }

    .error-title {
      margin-top: 16px;
      font-size: 20px;
      font-weight: 600;
      color: var(--text-primary);
    }

    .error-desc {
      margin-top: 8px;
      font-size: 14px;
      color: var(--text-secondary);
    }

    .error-actions {
      margin-top: 32px;
    }
  }
}
</style>
