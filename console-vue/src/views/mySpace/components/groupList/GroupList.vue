<template>
  <div class="group-list">
    <div class="option-title flex-box">
      <div class="title-content">
        <span class="title-text">短链分组<span class="group-count"> 共{{ groups?.length }}组</span></span>
      </div>
      <div class="hover-box add-button" style="width: 24px" @click="emit('addGroup')">
        <IconPlus class="add-icon" />
      </div>
    </div>
    <!-- 支持拖拽排序的分组列表 -->
    <ul class="sortOptions">
      <li v-for="(item, index) in groups" :key="item.gid" class="group-item"
        :style="{ animationDelay: Math.min(index * 45, 400) + 'ms' }">
        <div class="item-box flex-box hover-box" :class="{ selectedItem: selectedIndex === index }"
          @click="emit('select', index)">
          <div class="group-info">
            <IconGripVertical class="drag-icon" />
            <span class="over-text group-name">{{ item.name }}</span>
          </div>
          <div class="flex-box group-actions">
            <!-- 图标 -->
            <el-tooltip show-after="500" class="box-item" effect="dark" :content="'查看图表'" placement="bottom-end">
              <!-- shortLinkCount 为 0 或空时不展示图表入口 -->
              <el-icon v-if="!(item.shortLinkCount === 0 || item.shortLinkCount === null)" class="edit chart-icon"
                :class="{ zero: item.shortLinkCount === 0 }"
                @click="emit('openCharts', { describe: item.name, gid: item.gid, group: true })">
                <IconChart />
              </el-icon>
            </el-tooltip>
            <!-- 编辑按钮 -->
            <el-dropdown>
              <div class="block">
                <el-icon class="edit edit-icon" v-if="item.title !== '默认分组'">
                  <IconPen />
                </el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="emit('editGroup', item.gid, item.name)">编辑</el-dropdown-item>
                  <el-dropdown-item @click="emit('deleteGroup', item.gid)">删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <span class="item-length count-badge">{{ item.shortLinkCount ?? 0 }}</span>
          </div>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import Sortable from 'sortablejs'
import IconChart from '~icons/lucide/chart-column'
import IconPen from '~icons/lucide/square-pen'
import IconPlus from '~icons/lucide/plus'
import IconGripVertical from '~icons/lucide/grip-vertical'

defineProps({
  // 分组数据，由父组件持有并维护
  groups: Array,
  // 当前选中的分组下标
  selectedIndex: Number
})
const emit = defineEmits(['select', 'addGroup', 'editGroup', 'deleteGroup', 'openCharts', 'sortEnd'])
onMounted(() => {
  initSortable('sortOptions')
})
// 拖拽排序：DOM 顺序由 Sortable 调整，新旧下标抛给父组件同步数据与选中项
const initSortable = (className) => {
  const table = document.querySelector('.' + className)
  // 创建拖拽实例
  Sortable.create(table, {
    animation: 150, //动画
    // 结束拖动事件
    onEnd: ({ oldIndex, newIndex }) => {
      // 当oldIndex不等于newIndex时才需要同步
      if (newIndex !== oldIndex) {
        emit('sortEnd', oldIndex, newIndex)
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.group-list {
  // 宽度由父组件 MySpaceIndex 内联控制（默认 240px，拖拽手柄可调 200~400px）
  height: 100%;
  display: flex;
  flex-direction: column;
  background: var(--bg-primary);
  border: 1px solid var(--border-primary);
  border-radius: var(--radius-large);
  box-shadow: var(--shadow-light);
  overflow: hidden;
}

.flex-box {
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-md);
  justify-content: space-between;
}

.hover-box:hover {
  cursor: pointer;
  color: var(--el-color-primary);
  background-color: var(--bg-secondary);
  box-shadow: var(--shadow-light);
  border-radius: var(--radius-medium);
}

.option-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 56px;
  font-size: 15px;
  font-weight: 600;
  border-bottom: 1px solid var(--border-primary);
  color: var(--text-primary);
  flex-shrink: 0;

  .title-content {
    display: flex;
    align-items: center;
    gap: 8px;

    .title-text {
      font-size: 18px;
    }

    .group-count {
      font-size: 12px;
      font-weight: 400;
      color: var(--text-secondary);
      background: var(--bg-secondary);
      padding: 2px 8px;
      border-radius: var(--radius-large);
      margin-left: 8px;
    }
  }

  .add-button {
    .add-icon {
      width: 16px;
      height: 16px;
    }
  }
}

.sortOptions {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: var(--spacing-sm);

  .group-item {
    // backwards：延迟期间保持首帧隐藏，实现错峰入场；400ms 封顶避免长列表等待
    animation: slideIn 0.5s var(--ease-spring) backwards;

    &:nth-child(1) {
      animation-delay: 0.1s;
    }

    &:nth-child(2) {
      animation-delay: 0.2s;
    }

    &:nth-child(3) {
      animation-delay: 0.3s;
    }

    &:nth-child(4) {
      animation-delay: 0.4s;
    }

    &:nth-child(5) {
      animation-delay: 0.5s;
    }
  }
}

.item-box {
  height: 48px;
  width: 100%;
  font-weight: 500;
  color: var(--text-primary);
  border-radius: var(--radius-medium);
  margin: 2px var(--spacing-sm);
  width: calc(100% - var(--spacing-md));

  .group-info {
    display: flex;
    align-items: center;
    min-width: 0;

    .drag-icon {
      width: 13px;
      height: 13px;
      flex-shrink: 0;
      margin-right: 6px;
    }

    .group-name {
      font-weight: 500;
      line-height: 1;
    }
  }

  .group-actions {
    .chart-icon,
    .edit-icon {
      cursor: pointer;
    }

    .count-badge {
      background: var(--el-color-primary);
      color: white;
      padding: 2px 6px;
      border-radius: var(--radius-medium);
      font-size: 11px;
      font-weight: 600;
    }
  }
}

.item-box:hover {
  box-shadow: var(--shadow-medium);

  .group-actions {
    .edit {
      display: block;
      color: var(--el-color-primary);
    }

    .item-length {
      display: none !important;
    }
  }

  .group-info {
    .group-name {
      color: var(--el-color-primary);
    }
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.edit {
  display: none;
  margin-left: 5px;
  color: var(--text-tertiary);
  font-size: 18px;
}

.edit:hover {
  color: var(--el-color-primary);
  cursor: pointer;
}

.zero {
  color: var(--text-tertiary) !important;
}

.selectedItem {
  color: var(--el-color-primary) !important;
  background-color: var(--bg-secondary) !important;
  font-weight: 600 !important;
  border: 1px solid var(--border-primary);
  box-shadow: var(--shadow-medium);
}

.block:hover {
  color: var(--el-color-primary);

  .el-icon {
    color: var(--el-color-primary) !important;
  }
}

.over-text {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
}

// 提示框样式
.tooltip-base-box {
  width: 600px;
}
</style>
