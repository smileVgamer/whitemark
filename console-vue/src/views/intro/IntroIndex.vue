<template>
  <div class="intro-page">
    <!-- 顶部导航 -->
    <header class="intro-nav">
      <div class="nav-inner">
        <div class="nav-logo">
          <span class="logo-mark">
            <!-- 品牌标识：W 单字标，与侧边栏/登录页同一份矢量 -->
            <svg viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
              <path d="M3.9 6.8 L10 25.2 L16 13.2 L22 25.2 L28.1 6.8" stroke="currentColor" stroke-width="3.9"
                stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </span>
          <span class="logo-text">
            <span class="logo-name">白码短链</span>
            <span class="logo-en">whitemark</span>
          </span>
        </div>
        <el-button type="primary" class="nav-login" @click="toLogin">登录</el-button>
      </div>
    </header>

    <!-- Hero 区 -->
    <section class="hero">
      <p class="hero-eyebrow">运营推广人员的链接管理工具</p>
      <h1 class="hero-title">
        让每一个链接<br />
        <span class="hero-highlight">都创造可衡量的价值</span>
      </h1>
      <p class="hero-subtitle">
        白码短链（whitemark）——面向运营推广的短链接生成与数据统计平台。<br class="pc-only" />
        长链接一键转短链，访问数据实时可查，适用于短信营销、私域运营、内容推广等场景。
      </p>
      <div class="hero-actions">
        <el-button type="primary" size="large" class="cta-btn" @click="toLogin">免费使用</el-button>
        <el-button size="large" class="ghost-btn" @click="toLogin">登录账号</el-button>
      </div>
    </section>

    <!-- 核心功能四块 -->
    <section class="features">
      <h2 class="features-title">好用的短链工具，覆盖推广全流程</h2>
      <div class="feature-grid">
        <div class="feature-card" v-for="item in features" :key="item.title">
          <span class="feature-icon" v-html="item.icon"></span>
          <h3 class="feature-name">{{ item.title }}</h3>
          <p class="feature-desc">{{ item.desc }}</p>
        </div>
      </div>
    </section>

    <!-- 产品理念 -->
    <section class="values">
      <h2 class="values-title">我们致力于让链接管理变得简单高效</h2>
      <div class="value-grid">
        <div class="value-item" v-for="item in values" :key="item.title">
          <h3 class="value-name">{{ item.title }}</h3>
          <p class="value-desc">{{ item.desc }}</p>
        </div>
      </div>
    </section>

    <!-- 页脚 -->
    <footer class="intro-footer">
      © 2026 白码短链 whitemark · 让每一个链接都创造可衡量的价值
    </footer>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
// 介绍页 CTA 统一指向登录页
const toLogin = () => {
  router.push('/login')
}
// 核心功能四块（图标为内联 SVG，保持零依赖）
const features = [
  {
    title: '短链生成',
    desc: '粘贴长链接一键生成短链，支持有效期设置与自定义描述，转发分享更简洁。',
    icon: '<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M13 6l6 6-6 6M5 12h14" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>'
  },
  {
    title: '分组管理',
    desc: '分组归类短链资产，拖拽排序自由整理，链接再多也井井有条。',
    icon: '<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M3 7V5a2 2 0 0 1 2-2h2M17 3h2a2 2 0 0 1 2 2v2M21 17v2a2 2 0 0 1-2 2h-2M7 21H5a2 2 0 0 1-2-2v-2M3 12h18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>'
  },
  {
    title: '访问数据监控',
    desc: 'PV · UV · UIP 全维度统计报表，地区、终端、访客类型一屏尽览，效果可衡量。',
    icon: '<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M4 20V10M10 20V4M16 20v-8M22 20H2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>'
  },
  {
    title: '回收站',
    desc: '删除先进回收站，误删随时恢复，短链资产不丢失。',
    icon: '<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v6M14 11v6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>'
  }
]
// 产品理念四条（呼应小码「原则理念」结构，克制不过度承诺）
const values = [
  { title: '开箱即用', desc: '注册即可使用，一分钟生成你的第一条短链。' },
  { title: '数据优先', desc: '每一次点击都有记录，让推广效果可衡量、决策有依据。' },
  { title: '简单清晰', desc: '界面保持克制，常用操作一步直达，不为功能堆砌复杂度。' },
  { title: '稳定可靠', desc: '短链服务持续可用，误删可恢复，数据不丢失。' }
]
</script>

<style lang="scss" scoped>
// 介绍页：静态渐变背景 + 单列流式基础响应式；主色全部走全局主题变量，跟随主色候选联动
.intro-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, var(--brand-50) 0%, #ffffff 42%, var(--brand-50) 100%);
  color: var(--text-primary);
}

// ==================== 顶部导航 ====================
.intro-nav {
  padding: 20px 32px;

  .nav-inner {
    max-width: 1080px;
    margin: 0 auto;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .nav-logo {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;

    .logo-mark {
      width: 38px;
      height: 38px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: var(--radius-medium);
      background: linear-gradient(135deg, var(--el-color-primary), var(--el-color-primary-light-3));
      color: #fff;

      svg {
        width: 26px;
        height: 26px;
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
        color: var(--text-primary);
      }

      .logo-en {
        font-size: 11px;
        letter-spacing: 0.5px;
        color: var(--text-tertiary);
      }
    }
  }
}

// ==================== Hero 区 ====================
.hero {
  text-align: center;
  padding: 88px 24px 72px;

  .hero-eyebrow {
    font-size: 15px;
    font-weight: 500;
    letter-spacing: 3px;
    color: var(--el-color-primary);
  }

  .hero-title {
    margin-top: 18px;
    font-size: 52px;
    font-weight: 700;
    line-height: 1.25;
    letter-spacing: 1px;

    .hero-highlight {
      color: var(--el-color-primary);
    }
  }

  .hero-subtitle {
    margin-top: 24px;
    font-size: 17px;
    line-height: 1.8;
    color: var(--text-secondary);
  }

  .hero-actions {
    margin-top: 40px;
    display: flex;
    justify-content: center;
    gap: 8px;

    .cta-btn {
      padding: 22px 36px;
      font-size: 16px;
    }

    .ghost-btn {
      padding: 22px 32px;
      font-size: 16px;
    }
  }
}

// ==================== 核心功能 ====================
.features {
  max-width: 1080px;
  width: 100%;
  margin: 0 auto;
  padding: 0 24px 88px;
  flex: 1;

  .features-title {
    text-align: center;
    font-size: 28px;
    font-weight: 700;
    margin-bottom: 40px;
  }

  .feature-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
  }

  .feature-card {
    padding: 28px 24px;
    background: var(--bg-primary);
    border: 1px solid var(--border-primary);
    border-radius: var(--radius-large);
    box-shadow: var(--shadow-light);
    transition: all var(--animation-normal) var(--ease-out);

    &:hover {
      transform: translateY(-4px);
      box-shadow: var(--shadow-medium);
      border-color: var(--el-color-primary-light-7);
    }

    .feature-icon {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 48px;
      height: 48px;
      border-radius: var(--radius-medium);
      background: var(--el-color-primary-light-9);
      color: var(--el-color-primary);

      :deep(svg) {
        width: 24px;
        height: 24px;
      }
    }

    .feature-name {
      margin-top: 18px;
      font-size: 17px;
      font-weight: 600;
    }

    .feature-desc {
      margin-top: 10px;
      font-size: 14px;
      line-height: 1.7;
      color: var(--text-secondary);
    }
  }
}

// ==================== 产品理念 ====================
.values {
  max-width: 1080px;
  width: 100%;
  margin: 0 auto;
  padding: 0 24px 96px;

  .values-title {
    text-align: center;
    font-size: 26px;
    font-weight: 700;
    margin-bottom: 40px;
  }

  .value-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
  }

  .value-item {
    padding: 28px 22px;
    background: var(--bg-primary);
    border: 1px solid var(--border-primary);
    border-radius: var(--radius-large);
    text-align: center;
    transition: all var(--animation-normal) var(--ease-out);

    &:hover {
      transform: translateY(-4px);
      box-shadow: var(--shadow-medium);
      border-color: var(--el-color-primary-light-7);
    }

    .value-name {
      font-size: 16px;
      font-weight: 600;
      color: var(--el-color-primary);
    }

    .value-desc {
      margin-top: 10px;
      font-size: 13px;
      line-height: 1.7;
      color: var(--text-secondary);
    }
  }
}

// ==================== 页脚 ====================
.intro-footer {
  padding: 24px;
  text-align: center;
  font-size: 13px;
  color: var(--text-tertiary);
  border-top: 1px solid var(--border-primary);
}

// ==================== 基础响应式（单列流式） ====================
@media (max-width: 1024px) {
  .features .feature-grid,
  .values .value-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .pc-only {
    display: none;
  }

  .intro-nav {
    padding: 16px 20px;
  }

  .hero {
    padding: 56px 20px 48px;

    .hero-title {
      font-size: 32px;
    }

    .hero-subtitle {
      font-size: 15px;
    }
  }

  .features .feature-grid,
  .values .value-grid {
    grid-template-columns: 1fr;
  }

  .values {
    padding-bottom: 64px;
  }
}

// ==================== P3 入场编排 ====================
// 导航 → Hero 文案（眉题/标题/副标题/CTA 逐级错峰）→ 功能卡 → 理念卡
.intro-nav {
  animation: intro-in 0.5s var(--ease-spring) backwards;
}

.hero-eyebrow {
  animation: intro-up 0.55s var(--ease-spring) 0.08s backwards;
}

.hero-title {
  animation: intro-up 0.6s var(--ease-spring) 0.16s backwards;
}

.hero-subtitle {
  animation: intro-up 0.6s var(--ease-spring) 0.26s backwards;
}

.hero-actions {
  animation: intro-up 0.6s var(--ease-spring) 0.36s backwards;
}

.features .feature-card {
  animation: intro-up 0.6s var(--ease-spring) backwards;

  &:nth-child(1) { animation-delay: 0.42s; }
  &:nth-child(2) { animation-delay: 0.49s; }
  &:nth-child(3) { animation-delay: 0.56s; }
  &:nth-child(4) { animation-delay: 0.63s; }
}

.values .value-item {
  animation: intro-up 0.6s var(--ease-spring) backwards;

  &:nth-child(1) { animation-delay: 0.56s; }
  &:nth-child(2) { animation-delay: 0.63s; }
  &:nth-child(3) { animation-delay: 0.7s; }
  &:nth-child(4) { animation-delay: 0.77s; }
}

@keyframes intro-in {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes intro-up {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
