<template>
  <el-container class="common-layout">
    <!-- 左侧浅色白底导航栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="side-bar" :class="{ collapsed: isCollapse }">
      <div class="logo-box" @click="toMySpace">
        <span class="logo-icon">
          <!-- 品牌标识：W 单字标（等宽折带 + 圆头圆角转折） -->
          <svg class="logo-glyph" viewBox="0 0 32 32" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
            <path d="M3.9 6.8 L10 25.2 L16 13.2 L22 25.2 L28.1 6.8" stroke="currentColor" stroke-width="3.9"
              stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </span>
        <span class="logo-text">
          <span class="logo-name">白码短链</span>
          <span class="logo-en">whitemark</span>
        </span>
      </div>
      <el-menu class="side-menu" :router="true" :default-active="activeMenu" :collapse="isCollapse" :collapse-transition="false">
        <el-menu-item index="/home/space">
          <el-icon><IconLink /></el-icon>
          <template #title>短链接管理</template>
        </el-menu-item>
        <el-menu-item index="/home/recycleBin">
          <el-icon><IconTrash /></el-icon>
          <template #title>回收站</template>
        </el-menu-item>
        <el-menu-item index="/home/account">
          <el-icon><IconUser /></el-icon>
          <template #title>个人中心</template>
        </el-menu-item>
      </el-menu>
      <!-- 底部用户区域 -->
      <div class="user-box">
        <!-- tooltip 必须包在 dropdown 外层：dropdown 的触发器要求直接是元素节点，反序会导致点击失效 -->
        <el-tooltip :content="username" placement="right" :disabled="!isCollapse">
          <el-dropdown trigger="click" placement="top-start">
            <div class="user-info">
              <span class="avatar">{{ username ? username.slice(0, 1).toUpperCase() : 'U' }}</span>
              <span class="username">{{ username }}</span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="toMine">个人信息</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-tooltip>
      </div>
      <!-- 侧边栏收起/展开切换（悬浮于右边框中线） -->
      <div class="collapse-btn" :title="isCollapse ? '展开侧边栏' : '收起侧边栏'" @click="toggleCollapse">
        <el-icon>
          <IconChevronRight v-if="isCollapse" />
          <IconChevronLeft v-else />
        </el-icon>
      </div>
    </el-aside>
    <el-main class="main-area">
      <router-view v-slot="{ Component }">
        <!-- 不用 mode="out-in"：leave 进行中快速切换路由会导致 enter 取消、内容区空白（vuejs/core#5883）；leave 瞬时移除 -->
        <transition name="view-fade">
          <component :is="Component" />
        </transition>
      </router-view>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, getCurrentInstance } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { removeKey, removeUsername, getUsername } from '@/core/auth.js'
import { ElMessage } from 'element-plus'
import IconLink from '~icons/lucide/link-2'
import IconTrash from '~icons/lucide/trash-2'
import IconUser from '~icons/lucide/user'
import IconChevronLeft from '~icons/lucide/chevron-left'
import IconChevronRight from '~icons/lucide/chevron-right'
const { proxy } = getCurrentInstance()
const API = proxy.$API
const router = useRouter()
const route = useRoute()
// 侧边菜单激活项跟随当前路由
const activeMenu = computed(() => route.path)
const toMine = () => {
  router.push('/home' + '/account')
}
// 登出
const logout = async () => {
  // 会话已过期时接口报 401，本地登录态仍需清理，故吞掉异常
  await API.user.logout().catch(() => {})
  // 删除cookies中的token和username
  removeUsername()
  removeKey()
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  router.push('/login')
  ElMessage.success('成功退出！')
}
// 点击 logo 跳转到短链接管理
const toMySpace = () => {
  router.push('/home' + '/space')
}
const username = ref('')
// 侧边栏收起/展开（localStorage 记忆用户偏好）
const SIDEBAR_COLLAPSED_KEY = 'sidebar-collapsed'
const isCollapse = ref(localStorage.getItem(SIDEBAR_COLLAPSED_KEY) === '1')
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
  localStorage.setItem(SIDEBAR_COLLAPSED_KEY, isCollapse.value ? '1' : '0')
}
onMounted(() => {
  username.value = truncateText(getUsername() || '', 8)
})
// 辅助函数，用于截断文本
const truncateText = (text, maxLength) => {
  return text.length > maxLength ? text.slice(0, maxLength) + '...' : text
}
</script>

<style lang="scss" scoped>
.common-layout {
  height: 100vh;
}

.side-bar {
  position: relative;
  display: flex;
  flex-direction: column;
  background-color: var(--bg-primary);
  border-right: 1px solid var(--border-primary);
  box-shadow: var(--shadow-light);
  // 覆盖 el-aside 默认的 overflow:auto：裁剪会吞掉溢出边框的切换按钮并产生横向滚动条
  overflow: visible;
  // 宽度过渡实现收起/展开平滑动画（el-menu 的 collapse-transition 已关闭，避免双重抖动）
  // 时长与 .logo-box / .user-box 的内边距过渡共用同一令牌，保证三段动画同步收尾
  transition: width var(--animation-normal) var(--ease-out);
}

.logo-box {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-lg);
  border-bottom: 1px solid var(--border-primary);
  cursor: pointer;
  flex-shrink: 0;
  // 窄态下裁掉溢出的品牌文字。配合下面的 nowrap + flex-shrink:0，
  // 文字始终保持固有宽度、只被容器裁切，不会逐字竖排压成一坨
  overflow: hidden;
  // 左内边距随宽度动画平滑归位（收起态由 .collapsed 覆盖为「图标居中」的对称值）
  transition: padding var(--animation-normal) var(--ease-out);

  .logo-icon {
    width: 34px;
    height: 34px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: var(--radius-medium);
    background: linear-gradient(135deg, var(--el-color-primary), var(--el-color-primary-light-3));
    color: var(--text-light);
    margin-right: 10px;
    flex-shrink: 0;
    transition: margin-right var(--animation-normal) var(--ease-out);

    // W 单字标（viewBox 32，图形实占 28.1×22.3，视觉宽度约 20px）
    .logo-glyph {
      width: 23px;
      height: 23px;
      display: block;
    }
  }

  .logo-text {
    display: flex;
    flex-direction: column;
    // 不换行 + 不压缩：宽态、窄态、过渡全程尺寸恒定
    white-space: nowrap;
    flex-shrink: 0;
    // 展开时延后淡入：等侧边栏宽度基本长开再出现，避免文字挤在窄容器里的观感
    transition: opacity var(--animation-fast) var(--ease-out) 0.1s,
      transform var(--animation-fast) var(--ease-out) 0.1s;

    .logo-name {
      font-size: 16px;
      font-weight: 600;
      color: var(--text-primary);
      letter-spacing: 1px;
      line-height: 1.3;
    }

    .logo-en {
      font-size: 11px;
      color: var(--text-tertiary);
      letter-spacing: 0.5px;
      line-height: 1.3;
    }
  }
}

.side-menu {
  flex: 1;
  border-right: 0;
  overflow-y: auto;
  padding-top: var(--spacing-sm);
}

.user-box {
  flex-shrink: 0;
  border-top: 1px solid var(--border-primary);
  padding: var(--spacing-md) var(--spacing-lg);
  // 同 logo 区：窄态裁掉溢出的用户名，左内边距随宽度动画平滑归位
  overflow: hidden;
  transition: padding var(--animation-normal) var(--ease-out);

  .user-info {
    display: flex;
    align-items: center;
    cursor: pointer;
    transition: all var(--animation-normal) var(--ease-out);

    &:hover {
      transform: translateY(-1px);
    }
  }

  .avatar {
    width: 32px;
    height: 32px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    background: linear-gradient(135deg, var(--el-color-primary), var(--el-color-primary-light-3));
    color: var(--text-light);
    font-size: 14px;
    font-weight: 600;
    flex-shrink: 0;
  }

  .username {
    margin-left: 10px;
    font-size: 13px;
    font-weight: 500;
    color: var(--text-secondary);
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
    // nowrap 的 flex 子项默认 min-width:auto 会按内容宽度溢出，
    // 给 0 才真正吃得到 ellipsis（长用户名不再顶出侧边栏）
    min-width: 0;
    transition: opacity var(--animation-fast) var(--ease-out) 0.1s;
  }
}

// 收起态：只保留图标/logo，居中显示（菜单文字由 el-menu collapse 自隐藏，hover 弹出提示）
.side-bar.collapsed {
  .logo-box {
    // 34px 图标在收起侧边栏内水平居中：24px → 14.5px，随宽度动画平滑归位。
    // 减 1px 是 .side-bar 的右边框（border-box，内容盒实为 63px），否则图标会右偏 0.5px
    padding: 0 calc((64px - 1px - 34px) / 2);

    .logo-icon {
      margin-right: 0;
    }

    .logo-text {
      // 收起时立即淡出（不等宽度），之后由父级 overflow 裁切；
      // 不再用 display:none —— 那会让展开瞬间元素立刻重排，正是文字被挤扁的根因
      opacity: 0;
      transform: translateX(-6px);
      transition: opacity var(--animation-fast) var(--ease-out),
        transform var(--animation-fast) var(--ease-out);
    }
  }

  .user-box {
    // 32px 头像居中：24px → 15.5px（同样减掉 .side-bar 的 1px 右边框）
    padding: var(--spacing-md) calc((64px - 1px - 32px) / 2);

    .username {
      opacity: 0;
      transition: opacity var(--animation-fast) var(--ease-out);
    }
  }
}

// 右边框中线的收起/展开切换按钮
.collapse-btn {
  position: absolute;
  top: 50%;
  right: -12px;
  transform: translateY(-50%);
  z-index: 20;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: var(--bg-primary);
  border: 1px solid var(--border-primary);
  box-shadow: var(--shadow-light);
  color: var(--text-tertiary);
  font-size: 13px;
  cursor: pointer;
  user-select: none;
  transition: all var(--animation-fast) var(--ease-out);

  &:hover {
    color: var(--el-color-primary);
    border-color: var(--el-color-primary-light-5);
    box-shadow: var(--shadow-medium);
    transform: translateY(-50%) scale(1.1);
  }
}

.main-area {
  padding: 0;
  background-color: var(--bg-secondary);
  overflow: hidden;
}

:deep(.el-dropdown-menu) {
  border-radius: var(--radius-medium);
  border: 1px solid var(--border-primary);
  box-shadow: var(--shadow-medium);

  .el-dropdown-menu__item {
    color: var(--text-primary);
    transition: all var(--animation-normal) var(--ease-out);

    &:hover {
      background-color: var(--bg-secondary);
      color: var(--el-color-primary);
    }
  }
}
</style>
