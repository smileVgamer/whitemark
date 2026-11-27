<script setup>
// element汉化
import zhCn from 'element-plus/es/locale/lang/zh-cn'
</script>

<template>
  <el-config-provider :locale="zhCn">
    <router-view v-slot="{ Component }">
      <!-- 不用 mode="out-in"：Vue 3.3 中 leave 进行时再次切换路由会使 enter 被取消、页面永久空白（vuejs/core#5883）；
           leave 为瞬时移除（见 style.scss），无 leave 时长即无竞态窗口 -->
      <transition name="page-fade">
        <component :is="Component" />
      </transition>
    </router-view>
  </el-config-provider>
</template>
