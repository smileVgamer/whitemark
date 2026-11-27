<template>
  <div class="recycle-bin-page">
    <div class="table-box">
      <!-- 回收站信息头 -->
      <div class="recycle-bin-box">
        <span class="recycle-title">回收站</span>
        <span class="recycle-count">共{{ recycleBinNums }}条短链接</span>
      </div>
      <!-- 表格展示区域 -->
      <div class="table-wrapper">
        <!-- 首屏加载骨架屏 -->
        <div v-if="firstLoading" class="table-skeleton">
          <el-skeleton :rows="8" animated class="skeleton-rows" />
        </div>
        <el-table v-else :data="tableData" height="100%" style="width: 100%"
          :header-cell-style="{ background: '#f7f8fa', color: '#606266' }">
          <!-- 数据为空时展示的内容 -->
          <template #empty>
            <div style="height: 40vh; display: flex; align-items: center; justify-content: center" class="empty-state">
              <div class="empty-content">
                <div class="empty-text">暂无链接</div>
                <div class="empty-subtitle">回收站是空的</div>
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
                <!-- 复制链接按钮 -->
                <el-tooltip show-after="500" class="box-item" effect="dark" content="复制链接" placement="bottom-end">
                  <el-icon @click="copyUrl('http://' + scope.row.fullShortUrl)" class="table-edit copy-url">
                    <IconCopy />
                  </el-icon>
                </el-tooltip>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="访问次数" prop="times" width="120">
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
                <!-- 查看图表按钮 -->
                <el-tooltip show-after="500" class="box-item" effect="dark" content="查看图表" placement="bottom-end">
                  <el-icon class="table-edit chart-btn" @click="chartsVisible(scope.row)">
                    <IconChart />
                  </el-icon>
                </el-tooltip>
                <!-- 回收站中的恢复按钮 -->
                <el-tooltip show-after="500" class="box-item" effect="dark" content="恢复" placement="bottom-end">
                  <el-icon @click="recoverLink(scope.row)" class="table-edit recover-btn">
                    <IconUndo />
                  </el-icon>
                </el-tooltip>
                <!-- 回收站中的删除按钮 -->
                <el-tooltip show-after="500" class="box-item" effect="dark" content="删除" placement="bottom-end">
                  <el-popconfirm width="300" title="删除后短链跳转会失效，同时停止数据统计，这是一个不可逆的操作，是否删除?"
                    @confirm="removeLink(scope.row)">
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
          @size-change="queryRecycleBinPage" @current-change="queryRecycleBinPage" />
      </div>
    </div>
    <!-- 查看数据弹框 -->
    <ChartsInfo style="width: 880px" ref="chartsInfoRef" :title="chartsInfoTitle" :info="chartsInfo"
      :tableInfo="tableInfo" :isGroup="isGroup" :nums="nums" :favicon="favicon1" :originUrl="originUrl1"
      @changeTime="changeTime" @changePage="changePage" top="60px"></ChartsInfo>
    <!-- 恢复分组选择弹框 -->
    <el-dialog v-model="recoverDialogVisible" title="恢复短链接" style="width: 420px">
      <el-form>
        <el-form-item label="恢复至分组：" :label-width="formLabelWidth">
          <el-select v-model="recoverTargetGid" placeholder="请选择分组" style="width: 100%">
            <el-option v-for="group in recoverGroupList" :key="group.gid" :label="group.name" :value="group.gid" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="recoverDialogVisible = false">取消</el-button>
          <el-button type="primary" :disabled="!recoverTargetGid" :loading="recoverLoading"
            @click="confirmRecoverLink">恢复</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'
import ChartsInfo from '@/views/mySpace/components/chartsInfo/ChartsInfo.vue'
import { useCharts } from '@/views/mySpace/components/chartsInfo/useCharts'
import defaultImg from '@/assets/png/短链默认图标.png'
import QRCode from '@/views/mySpace/components/qrCode/QRCode.vue'
import IconCopy from '~icons/lucide/copy'
import IconChart from '~icons/lucide/chart-column'
import IconUndo from '~icons/lucide/undo-2'
import IconTrash from '~icons/lucide/trash-2'
import IconHourglass from '~icons/lucide/hourglass'

const { proxy } = getCurrentInstance()
const API = proxy.$API
// 图表弹框逻辑（与短链接管理页共用）
const {
  chartsInfoRef,
  chartsInfoTitle,
  chartsInfo,
  tableInfo,
  nums,
  favicon1,
  originUrl1,
  isGroup,
  chartsVisible,
  changeTime,
  changePage
} = useCharts()

const tableData = ref([])
// 首屏加载骨架屏标记（翻页时表格保持可见不闪骨架）
const firstLoading = ref(false)
const totalNums = ref(0)
const recycleBinNums = ref(0) // 回收站中的数量
const pageParams = reactive({
  current: 1,
  size: 15
})
// 获取回收站分页数据
const queryRecycleBinPage = () => {
  const firstLoad = tableData.value.length === 0
  firstLoading.value = firstLoad
  API.smallLinkPage
    .queryRecycleBin({ current: pageParams.current, size: pageParams.size })
    .then((res) => {
      tableData.value = res.data?.data?.records
      totalNums.value = +res.data?.data?.total
      recycleBinNums.value = totalNums.value
    })
    .finally(() => {
      firstLoading.value = false
    })
}
onMounted(() => {
  queryRecycleBinPage()
})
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
// 回收站中恢复：弹出分组选择框，可选择恢复到当前已有任意分组（原分组可能已被删除）
const recoverDialogVisible = ref(false)
const recoverGroupList = ref([])
const recoverTargetGid = ref()
const recoverLoading = ref(false)
const formLabelWidth = '110px'
let recoverLinkRow = null
const recoverLink = (data) => {
  recoverLinkRow = data
  API.group
    .queryGroup()
    .then((res) => {
      recoverGroupList.value = res.data?.data ?? []
      // 默认选中短链接原分组，原分组已被删除时选中第一个可选分组
      recoverTargetGid.value = recoverGroupList.value.some((group) => group.gid === data.gid)
        ? data.gid
        : recoverGroupList.value[0]?.gid
      recoverDialogVisible.value = true
    })
    .catch(() => {
      ElMessage.error('获取分组列表失败')
    })
}
const confirmRecoverLink = () => {
  const { gid, fullShortUrl } = recoverLinkRow
  recoverLoading.value = true
  API.smallLinkPage
    .recoverLink({ gid, fullShortUrl, targetGid: recoverTargetGid.value })
    .then((res) => {
      if (res?.data?.code !== '0' && res?.data?.code !== 200) {
        ElMessage.error(res.data?.message || '恢复失败')
        return
      }
      ElMessage.success('恢复成功')
      recoverDialogVisible.value = false
      queryRecycleBinPage()
    })
    .catch(() => {
      ElMessage.error('恢复失败')
    })
    .finally(() => {
      recoverLoading.value = false
    })
}
// 从回收站中删除
const removeLink = (data) => {
  const { gid, fullShortUrl } = data
  API.smallLinkPage
    .removeLink({ gid, fullShortUrl })
    .then((res) => {
      if (res?.data?.code !== '0') {
        ElMessage.error(res.data.message)
      } else {
        ElMessage.success('删除成功')
        queryRecycleBinPage()
      }
    })
    .catch(() => {
      ElMessage.error('删除失败')
    })
}
</script>

<style lang="scss" scoped>
.recycle-bin-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: var(--spacing-md) var(--spacing-lg) 0;
  overflow: hidden;
}

.table-box {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  background-color: var(--bg-primary);
  border-radius: var(--radius-large);
  box-shadow: var(--shadow-light);
  overflow: hidden;
  animation: fadeInUp var(--animation-slow) var(--ease-out);
}

.recycle-bin-box {
  height: 64px;
  display: flex;
  align-items: center;
  padding-left: var(--spacing-lg);
  border-bottom: 1px solid var(--border-primary);
  flex-shrink: 0;

  .recycle-title {
    font-size: 20px;
    margin-right: 5px;
    font-weight: 600;
    color: var(--text-primary);
  }

  .recycle-count {
    color: var(--text-secondary);
    font-size: 14px;
    background: var(--bg-secondary);
    padding: 4px 8px;
    border-radius: var(--radius-large);
  }
}

.table-wrapper {
  flex: 1;
  min-height: 0;
  display: flex;
}

// 首屏骨架屏
.table-skeleton {
  flex: 1;
  padding: 16px 20px;
  overflow: hidden;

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

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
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

  &.delete-btn:hover {
    color: #f56c6c;
  }

  &.recover-btn:hover {
    color: #e6a23c;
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
    border-radius: var(--radius-small);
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
