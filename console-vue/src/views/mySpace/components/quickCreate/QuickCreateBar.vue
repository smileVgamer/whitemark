<template>
  <div class="quick-create-bar">
    <span class="bar-label">
      <el-icon><IconLink /></el-icon>
      <span>快捷创建</span>
    </span>
    <el-input
      v-model="quickUrl"
      class="bar-input"
      clearable
      placeholder="请输入 http:// 或 https:// 开头的链接，回车或点击右侧按钮创建短链"
      @keyup.enter="handleCreate"
    />
    <el-button type="primary" class="bar-button" @click="handleCreate">创建</el-button>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['quickCreate'])
const quickUrl = ref('')
// 与 CreateLink 保持一致的链接格式校验
const reg =
  /^(https?:\/\/(([a-zA-Z0-9]+-?)+[a-zA-Z0-9]+\.)+(([a-zA-Z0-9]+-?)+[a-zA-Z0-9]+))(:\d+)?(\/.*)?(\?.*)?(#.*)?$/
const handleCreate = () => {
  const url = (quickUrl.value || '').trim()
  if (!url) {
    ElMessage.warning('请先输入链接')
    return
  }
  if (!reg.test(url)) {
    ElMessage.warning('请输入 http:// 或 https:// 开头的链接')
    return
  }
  // 链接交给父组件打开创建弹框并预填，输入框即时清空
  emit('quickCreate', url)
  quickUrl.value = ''
}
</script>

<style lang="scss" scoped>
.quick-create-bar {
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-lg);
  background: var(--bg-primary);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-large);
  box-shadow: var(--shadow-light);
  margin-bottom: var(--spacing-md);
  flex-shrink: 0;

  .bar-label {
    display: flex;
    align-items: center;
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
    margin-right: var(--spacing-lg);
    flex-shrink: 0;

    .el-icon {
      margin-right: 6px;
      color: var(--el-color-primary);
    }
  }

  .bar-input {
    flex: 1;
    margin-right: var(--spacing-md);
  }

  .bar-button {
    width: 96px;
    flex-shrink: 0;
  }
}
</style>
