<template>
  <div class="link-table">
    <!-- 创建入口 -->
    <div class="buttons-box">
      <div style="width: 100%; display: flex" class="action-buttons">
        <el-button class="addButton action-btn" type="primary" style="width: 130px; margin-right: 10px"
          @click="emit('create')">
          创建短链
        </el-button>
        <el-button class="batch-btn action-btn" style="width: 130px; margin-right: 10px" @click="emit('batchCreate')">
          批量创建
        </el-button>
      </div>
    </div>
    <!-- 表格展示区域 -->
    <div class="table-wrapper">
      <!-- 首屏加载骨架屏（翻页/切分组时表格保持可见，不闪骨架） -->
      <div v-if="firstLoading" class="table-skeleton">
        <div class="skeleton-toolbar">
          <el-skeleton-item variant="rect" style="width: 110px; height: 32px; border-radius: var(--radius-small)" />
          <el-skeleton-item variant="rect" style="width: 130px; height: 32px; border-radius: var(--radius-small)" />
        </div>
        <el-skeleton :rows="8" animated class="skeleton-rows" />
      </div>
      <el-table v-else :data="tableData" height="100%" style="width: 100%" class="animated-table"
        :header-cell-style="{ background: '#f7f8fa', color: '#606266' }">
        <!-- 数据为空时展示的内容 -->
        <template #empty>
          <div style="height: 40vh; display: flex; align-items: center; justify-content: center" class="empty-state">
            <div class="empty-content">
              <div class="empty-text">暂无链接</div>
              <div class="empty-subtitle">创建您的第一个短链接吧！</div>
            </div>
          </div>
        </template>
        <el-table-column type="selection" width="35" />
        <el-table-column label="短链接信息" prop="info" min-width="300">
          <template #default="scope">
            <div class="table-link-box" :class="{
              isExpire: scope?.row?.validDateType === 1 && !isExpire(scope?.row?.validDate)
            }">
              <img :src="getImgUrl(scope.row.favicon)" :key="scope?.row?.id" referrerpolicy="no-referrer" @error="onFaviconError" width="20" height="20" alt="" class="link-favicon" />
              <div class="name-date">
                <el-tooltip show-after="500" :content="scope.row.describe">
                  <span class="link-title">{{ scope.row.describe }}</span>
                </el-tooltip>
                <div class="time" style="display: flex">
                  <span class="create-time">{{ scope.row.createTime }}</span>
                  <el-tooltip show-after="500" v-if="scope?.row?.validDate" :content="'到期时间：' + scope?.row?.validDate">
                    <IconHourglass v-if="isExpire(scope?.row?.validDate)" class="expire-icon" />
                    <div v-else class="expired-badge"><span>已失效</span></div>
                  </el-tooltip>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="短链接网址" prop="url" min-width="300">
          <template #default="scope">
            <div class="table-url-box">
              <!-- 当失效后就不能在点击跳转了 -->
              <el-link type="primary" :underline="false" target="_blank"
                :disabled="scope?.row?.validDateType === 1 && !isExpire(scope?.row?.validDate)"
                :href="'http://' + scope.row.fullShortUrl" class="short-url">{{ scope.row.domain.replace(/:\d+$/, '') + '/' + scope.row.shortUri }}</el-link>
              <el-tooltip show-after="500" :content="scope.row.originUrl">
                <span class="origin-url">{{ scope.row.originUrl }}</span>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="copy" width="170">
          <template #default="scope">
            <div style="display: flex; align-items: center" class="action-column">
              <!-- 二维码 -->
              <QRCode :url="'http://' + scope.row.fullShortUrl"></QRCode>
              <!-- 表格中的复制链接按钮 -->
              <el-tooltip show-after="500" class="box-item" effect="dark" content="复制链接" placement="bottom-end">
                <el-icon @click="copyUrl('http://' + scope.row.fullShortUrl)" class="table-edit copy-url">
                  <IconCopy />
                </el-icon>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="访问次数" prop="times" width="120">
          <template #header>
            <el-dropdown>
              <div :class="{ orderIndex: orderIndex === 1 }" class="block" style="margin-top: 3px">
                <span>访问次数</span>
                <el-icon>
                  <IconCaretDown />
                </el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-item @click="changeOrderTag('todayPv', 1)">今日访问次数</el-dropdown-item>
                <el-dropdown-item @click="changeOrderTag('totalPv', 1)">累计访问次数</el-dropdown-item>
              </template>
            </el-dropdown>
          </template>
          <template #default="scope">
            <div class="times-box">
              <div class="today-box">
                <span class="label">今日</span>
                <span class="value today-value">{{ scope.row.todayPv }}</span>
              </div>
              <div class="total-box">
                <span class="label">累计</span>
                <span class="value total-value">{{ scope.row.totalPv }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="访问人数" prop="people" width="120">
          <template #header>
            <el-dropdown>
              <div :class="{ orderIndex: orderIndex === 2 }" class="block" style="margin-top: 3px">
                <span>访问人数</span>
                <el-icon>
                  <IconCaretDown />
                </el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-item @click="changeOrderTag('todayUv', 2)">今日访问人数</el-dropdown-item>
                <el-dropdown-item @click="changeOrderTag('totalUv', 2)">累计访问人数</el-dropdown-item>
              </template>
            </el-dropdown>
          </template>
          <template #default="scope">
            <div class="times-box">
              <div class="today-box">
                <span class="label">今日</span>
                <span class="value today-value">{{ scope.row.todayUv }}</span>
              </div>
              <div class="total-box">
                <span class="label">累计</span>
                <span class="value total-value">{{ scope.row.totalUv }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="IP数" prop="IP" width="120">
          <template #header>
            <el-dropdown>
              <div :class="{ orderIndex: orderIndex === 3 }" class="block" style="margin-top: 3px">
                <span>IP数</span>
                <el-icon>
                  <IconCaretDown />
                </el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-item @click="changeOrderTag('todayUip', 3)">今日IP数</el-dropdown-item>
                <el-dropdown-item @click="changeOrderTag('totalUip', 3)">累计IP数</el-dropdown-item>
              </template>
            </el-dropdown>
          </template>
          <template #default="scope">
            <div class="times-box">
              <div class="today-box">
                <span class="label">今日</span>
                <span class="value today-value">{{ scope.row.todayUip }}</span>
              </div>
              <div class="total-box">
                <span class="label">累计</span>
                <span class="value total-value">{{ scope.row.totalUip }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="180">
          <template #default="scope">
            <div style="display: flex; align-items: center" class="operation-column">
              <!-- 表格中的数据按钮 -->
              <el-tooltip show-after="500" class="box-item" effect="dark" content="查看图表" placement="bottom-end">
                <el-icon class="table-edit chart-btn" @click="emit('openCharts', scope.row)">
                  <IconChart />
                </el-icon>
              </el-tooltip>
              <!-- 表格中的编辑按钮 -->
              <el-tooltip show-after="500" class="box-item" effect="dark" content="编辑" placement="bottom-end">
                <el-icon @click="editLink(scope.row)" class="table-edit edit-btn">
                  <IconPen />
                </el-icon>
              </el-tooltip>
              <!-- 删除按钮 -->
              <el-tooltip show-after="500" class="box-item" effect="dark" content="删除" placement="bottom-end">
                <el-popconfirm width="100" title="是否移入回收站" @confirm="toRecycleBin(scope.row)">
                  <template #reference>
                    <el-icon class="table-edit delete-btn">
                      <IconTrash />
                    </el-icon>
                  </template>
                </el-popconfirm>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <!-- 分页器 -->
    <div class="pagination-block">
      <el-pagination v-model:current-page="pageParams.current" v-model:page-size="pageParams.size"
        :page-sizes="[10, 15, 20, 30]" layout="total, sizes, prev, pager, next, jumper" :total="totalNums"
        @size-change="queryPage" @current-change="queryPage" />
    </div>
    <!-- 修改短链信息弹框 -->
    <el-dialog v-model="isEditLink" title="编辑链接" @close="afterEditClose">
      <EditLink ref="editLinkRef" :editData="editData" :groupInfo="groups" @onSubmit="coverEditLink"
        @updatePage="updatePage" @cancel="coverEditLink"></EditLink>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'
import EditLink from '../editLink/EditLink.vue'
import defaultImg from '@/assets/png/短链默认图标.png'
import QRCode from '../qrCode/QRCode.vue'
import IconCaretDown from '~icons/lucide/chevron-down'
import IconCopy from '~icons/lucide/copy'
import IconChart from '~icons/lucide/chart-column'
import IconPen from '~icons/lucide/square-pen'
import IconTrash from '~icons/lucide/trash-2'
import IconHourglass from '~icons/lucide/hourglass'

const props = defineProps({
  // 当前选中分组的 gid，变化时重新查询
  gid: String,
  // 分组数据，供编辑弹框的分组选择器使用
  groups: Array
})
const emit = defineEmits(['create', 'batchCreate', 'openCharts', 'groupChanged'])
const { proxy } = getCurrentInstance()
const API = proxy.$API
const orderIndex = ref(0)
const tableData = ref([])
// 首屏加载中标记：首屏用骨架屏代替 spinner，翻页/切分组时表格保持可见
const firstLoading = ref(false)
const totalNums = ref(0)
const pageParams = reactive({
  gid: null,
  current: 1,
  size: 15,
  orderTag: null
})
// 分组切换时重新查询当前分组数据
watch(
  () => props.gid,
  () => {
    queryPage()
  }
)
onMounted(() => {
  queryPage()
})
// 查询当前分组的短链接分页数据
const queryPage = async () => {
  // 分组数据尚未加载完成时跳过，等 gid 就绪后由 watch 触发
  if (!props.gid) {
    return
  }
  pageParams.gid = props.gid
  const firstLoad = tableData.value.length === 0
  firstLoading.value = firstLoad
  const res = await API.smallLinkPage.queryPage(pageParams)
  if (res?.data.success) {
    tableData.value = res.data?.data?.records
    totalNums.value = +res.data?.data?.total
  } else {
    ElMessage.error(res?.data.message)
  }
  firstLoading.value = false
}
// 表头排序：orderTag 为 null 表示按创建时间（默认）
// 「短链接信息」列的下拉已移除（其唯一选项即默认排序），因此重复点击当前排序项时
// 回到默认创建时间排序，保证用户仍可撤销排序选择
const changeOrderTag = (tag, index) => {
  if (orderIndex.value === index) {
    pageParams.orderTag = null
    orderIndex.value = 0
    return
  }
  pageParams.orderTag = tag
  orderIndex.value = index
}
watch(
  () => pageParams.orderTag,
  () => {
    queryPage()
  }
)
const getImgUrl = (url) => {
  return url ?? defaultImg
}
// 目标站 CDN 防盗链（Referer 校验）或地址失效导致图标加载失败时，回落为默认图标；仅替换一次防止死循环
const onFaviconError = (e) => {
  if (e.target.dataset.fb) return
  e.target.dataset.fb = '1'
  e.target.src = defaultImg
}
// 判断链接是否过期
const isExpire = (validDate) => {
  if (validDate) {
    const date = new Date(validDate).getTime()
    return new Date().getTime() < date
  }
}
// 复制链接：优先使用剪贴板 API，失败时降级为 execCommand（兼容 http 等非安全上下文）
const copyUrl = async (url) => {
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('链接复制成功!')
  } catch (e) {
    const eInput = document.createElement('input')
    eInput.value = url
    document.body.appendChild(eInput)
    eInput.select()
    const copyText = document.execCommand('Copy')
    eInput.remove()
    if (copyText) {
      ElMessage.success('链接复制成功!')
    } else {
      ElMessage.error('复制失败，请手动复制')
    }
  }
}
// 修改短链信息
const isEditLink = ref(false) // 是否展示编辑弹框
const editLinkRef = ref()
const editData = ref() // 编辑弹框的数据
const editLink = (data) => {
  editData.value = data
  isEditLink.value = true
}
// 隐藏弹框
const coverEditLink = () => {
  isEditLink.value = false
}
// 编辑成功后刷新列表并通知父组件刷新分组计数
const updatePage = () => {
  queryPage()
  emit('groupChanged')
}
// 编辑弹框关闭后重置表单
const afterEditClose = () => {
  if (editLinkRef.value) {
    editLinkRef.value.initFormData()
  }
}
// 移动到回收站
const toRecycleBin = (data) => {
  const { gid, fullShortUrl } = data
  API.smallLinkPage
    .toRecycleBin({ gid, fullShortUrl })
    .then((res) => {
      if (res?.data?.code !== '0') {
        ElMessage.error(res.data.message)
      } else {
        ElMessage.success('删除成功')
        queryPage()
        emit('groupChanged')
      }
    })
    .catch(() => {
      ElMessage.error('删除失败')
    })
}
defineExpose({
  // 供父组件在创建/分组变更后主动刷新列表
  queryPage
})
</script>

<style lang="scss" scoped>
.link-table {
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: var(--bg-primary);
  border-radius: var(--radius-large);
  box-shadow: var(--shadow-light);
  overflow: hidden;
  animation: fadeInUp var(--animation-slow) var(--ease-out);
}

.buttons-box {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-primary);
  flex-shrink: 0;

  .action-buttons {
    .action-btn {
      position: relative;
      overflow: hidden;
    }

    .addButton {
      background: linear-gradient(135deg, var(--el-color-primary), var(--el-color-primary-light-3));
      border: none;
    }

    .batch-btn {
      background: linear-gradient(135deg, #67c23a, #85ce61);
      border: none;
      color: white;

      &:hover {
        background: linear-gradient(135deg, #85ce61, #95d475);
      }
    }
  }
}

.table-wrapper {
  flex: 1;
  min-height: 0;
  display: flex;
}

// 首屏骨架屏：模拟真实表格结构（工具条 + 行），加载完成无跳动切换
.table-skeleton {
  flex: 1;
  padding: 16px 20px;
  overflow: hidden;

  .skeleton-toolbar {
    display: flex;
    gap: 10px;
    margin-bottom: 20px;
  }

  .skeleton-rows {
    :deep(.el-skeleton__row) {
      height: 44px;
      align-items: center;
    }
  }
}

.pagination-block {
  display: flex;
  justify-content: center;
  padding: 12px 0;
  flex-shrink: 0;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.block:hover {
  color: var(--el-color-primary);

  .el-icon {
    color: var(--el-color-primary) !important;
  }
}

.orderIndex {
  color: var(--el-color-primary);
}

.table-edit {
  font-size: 18px;
  margin-right: 12px;
  color: var(--el-color-primary);
  cursor: pointer;

  &:last-child {
    margin-right: 0;
  }

  &.chart-btn:hover {
    color: #409eff;
  }

  &.edit-btn:hover {
    color: #67c23a;
  }

  &.delete-btn:hover {
    color: #f56c6c;
  }
}

.copy-url {
  margin-left: 10px;
}

// 空状态样式
.empty-state {
  .empty-content {
    text-align: center;
    animation: fadeInUp var(--animation-slow) var(--ease-out);

    .empty-text {
      font-size: 18px;
      font-weight: 600;
      color: var(--text-primary);
      margin-bottom: 8px;
    }

    .empty-subtitle {
      font-size: 14px;
      color: var(--text-secondary);
    }
  }
}

.table-link-box {
  display: flex;
  align-items: center;

  .link-favicon {
    border-radius: 4px;
  }

  .name-date {
    display: flex;
    flex-direction: column;
    margin-left: var(--spacing-md);

    .link-title {
      font-size: 15px;
      font-weight: 500;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 1;
      color: var(--text-primary);

      &:hover {
        color: var(--el-color-primary);
      }
    }

    .time {
      display: flex;
      align-items: center;

      .create-time {
        font-size: 12px;
        color: var(--text-secondary);
      }

      .expire-icon {
        width: 18px;
        height: 18px;
        margin-left: 10px;
        animation: pulse 2s var(--ease-in-out) infinite;
      }

      .expired-badge {
        border: 1px solid #ff4757;
        border-radius: var(--radius-small);
        line-height: 20px;
        font-size: 12px;
        transform: scale(0.8);
        color: #ff4757;
        padding: 0 6px;
        background-color: rgba(255, 71, 87, 0.1);

        span {
          font-weight: 600;
        }
      }
    }
  }
}

.isExpire {
  .name-date {
    .link-title {
      color: var(--text-tertiary);
    }

    .time {
      .expired-badge {
        span {
          font-weight: 600;
          color: #ff4757;
        }
      }
    }
  }
}

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

.table-url-box {
  display: flex;
  flex-direction: column;
  align-items: flex-start;

  .short-url {
    font-weight: 500;
  }

  .origin-url {
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 1;
    color: var(--text-secondary);
    font-size: 12px;
    margin-top: 4px;
  }
}

.times-box {
  display: flex;
  flex-direction: column;

  .today-box,
  .total-box {
    display: flex;
    align-items: center;
    margin-bottom: 2px;

    .label {
      font-size: 13px;
      font-weight: 400;
      margin-right: 10px;
      color: var(--text-secondary);
    }

    .value {
      font-size: 13px;
      font-weight: 600;
      color: var(--text-primary);
    }

    .today-value {
      color: var(--el-color-primary);
    }

    .total-value {
      color: var(--text-primary);
    }
  }
}

.action-column,
.operation-column {
  .table-edit {
    margin-right: 12px;

    &:last-child {
      margin-right: 0;
    }
  }
}

// 提示框样式
.tooltip-base-box {
  width: 600px;
}
</style>
