<template>
  <div class="my-space">
    <!-- 顶部快捷创建栏 -->
    <QuickCreateBar @quickCreate="openQuickCreate" />
    <div class="body-box" :class="{ resizing: isResizing }">
      <!-- 左侧分组列表（宽度由父组件控制：默认 240px，拖拽手柄可调 200~400px） -->
      <GroupList
        :style="{ width: groupWidth + 'px', flexShrink: 0 }"
        :groups="editableTabs"
        :selectedIndex="selectedIndex"
        @select="changeSelectIndex"
        @addGroup="showAddGroup"
        @editGroup="showEditGroup"
        @deleteGroup="deleteGroup"
        @openCharts="chartsVisible"
        @sortEnd="handleSortEnd"
      />
      <!-- 分组面板调宽手柄：拖拽调整，双击恢复默认 -->
      <div class="resize-handle" title="拖拽调整分组面板宽度，双击恢复默认" @mousedown="startResize"
        @dblclick="resetGroupWidth"></div>
      <!-- 右侧短链接列表 -->
      <div class="content-box">
        <LinkTable
          ref="linkTableRef"
          :gid="currentGid"
          :groups="editableTabs"
          @create="isAddSmallLink = true"
          @batchCreate="isAddSmallLinks = true"
          @openCharts="chartsVisible"
          @groupChanged="getGroupInfo()"
        />
      </div>
    </div>
    <!-- 查看数据弹框 -->
    <ChartsInfo style="width: 880px" ref="chartsInfoRef" :title="chartsInfoTitle" :info="chartsInfo"
      :tableInfo="tableInfo" :isGroup="isGroup" :nums="nums" :favicon="favicon1" :originUrl="originUrl1"
      @changeTime="changeTime" @changePage="changePage" top="60px"></ChartsInfo>
    <!-- 新建分组弹框 -->
    <el-dialog v-model="isAddGroup" title="新建短链接分组" style="width: 40%">
      <el-form :model="form">
        <el-form-item label="分组名称：" :label-width="formLabelWidth">
          <el-input autocomplete="off" v-model="newGroupName" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="isAddGroup = false">取消</el-button>
          <el-button type="primary" @click="addGroup" :disabled="addGroupLoading"> 确认 </el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 编辑分组弹框 -->
    <el-dialog v-model="isEditGroup" title="编辑短链接分组" style="width: 40%">
      <el-form :model="form">
        <el-form-item label="分组名称：" :label-width="formLabelWidth">
          <el-input autocomplete="off" v-model="editGroupName" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="isEditGroup = false">取消</el-button>
          <el-button type="primary" @click="editGroup" :disabled="editGroupLoading">
            确认
          </el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 创建短链弹框 -->
    <el-dialog @close="afterAddLink" v-model="isAddSmallLink" title="创建链接">
      <el-tabs class="demo-tabs">
        <el-tab-pane>
          <template #label>
            <span class="custom-tabs-label">
              <el-icon>
                <IconLink />
              </el-icon>
              <span>普通跳转</span>
            </span>
          </template>
          <CreateLink ref="createLink1Ref" :groupInfo="editableTabs" @onSubmit="addLink" @cancel="cancelAddLink"
            :defaultGid="currentGid" :is-single="true" :initialUrl="quickUrl"></CreateLink>
        </el-tab-pane>
        <el-tab-pane>
          <template #label>
            <span class="custom-tabs-label">
              <el-icon>
                <IconShuffle />
              </el-icon>
              <span>随机跳转</span>
            </span> </template>暂未开发</el-tab-pane>
      </el-tabs>
    </el-dialog>
    <!-- 批量创建短链弹框 -->
    <el-dialog @close="afterAddLink" v-model="isAddSmallLinks" title="批量链接">
      <CreateLinks ref="createLink2Ref" :groupInfo="editableTabs" @onSubmit="addLink" @cancel="cancelAddLink"
        :defaultGid="currentGid"></CreateLinks>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, getCurrentInstance } from 'vue'
import ChartsInfo from './components/chartsInfo/ChartsInfo.vue'
import { useCharts } from './components/chartsInfo/useCharts'
import CreateLink from './components/createLink/CreateLink.vue'
import CreateLinks from './components/createLink/CreateLinks.vue'
import GroupList from './components/groupList/GroupList.vue'
import LinkTable from './components/linkTable/LinkTable.vue'
import QuickCreateBar from './components/quickCreate/QuickCreateBar.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import IconLink from '~icons/lucide/link-2'
import IconShuffle from '~icons/lucide/shuffle'

const { proxy } = getCurrentInstance()
const API = proxy.$API
// 图表弹框逻辑（分组图表与单链图表共用）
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

const linkTableRef = ref()
const createLink1Ref = ref()
const createLink2Ref = ref()
const selectedIndex = ref(0)
const editableTabs = ref([])
// 当前选中分组的 gid，作为表格与创建弹框的分组依据
const currentGid = computed(() => editableTabs.value?.[selectedIndex.value]?.gid)
// 图表弹框展示的分组短链数：原先在 queryPage 内赋值，拆分后随分组数据与选中项联动
watch(
  [editableTabs, selectedIndex],
  () => {
    nums.value = editableTabs.value?.[selectedIndex.value]?.shortLinkCount || 0
  }
)
// 获取分组信息，更新页面的分组模块
const getGroupInfo = async (fn) => {
  const res = await API.group.queryGroup()
  editableTabs.value = res.data?.data?.reverse()
  fn && fn()
}
getGroupInfo()
// 点击分组中的选项
const changeSelectIndex = (index) => {
  selectedIndex.value = index
}
// 将原来的数据转化为拖拽后传给后端的数据格式
const transformGroupData = (oldIndex, newIndex) => {
  // 相当于直接对展示数据进行修改
  const formData = editableTabs.value
  const tempData = formData.splice(oldIndex, 1)
  formData.splice(newIndex, 0, tempData[0])
  formData.forEach((item, index) => {
    item.sortOrder = index
  })
  return formData
}
// 拖拽结束后同步选中下标并保存排序
const handleSortEnd = async (oldIndex, newIndex) => {
  // 对于不同情况下数据变化后的选中数据的实现
  if (selectedIndex.value === oldIndex) {
    selectedIndex.value = newIndex
  } else if (
    oldIndex < newIndex &&
    selectedIndex.value > oldIndex &&
    selectedIndex.value <= newIndex
  ) {
    selectedIndex.value = selectedIndex.value - 1
  } else if (
    oldIndex > newIndex &&
    selectedIndex.value < oldIndex &&
    selectedIndex.value >= newIndex
  ) {
    selectedIndex.value = selectedIndex.value + 1
  }
  await API.group.sortGroup(transformGroupData(oldIndex, newIndex))
}
// 添加分组相关
const isAddGroup = ref(false)
const newGroupName = ref()
const addGroupLoading = ref(false)
// 展示添加分组弹框
const showAddGroup = () => {
  newGroupName.value = ''
  isAddGroup.value = true
}
// 添加分组
const addGroup = async () => {
  addGroupLoading.value = true
  const res1 = await API.group.addGroup({ name: newGroupName.value })
  if (res1?.data.success) {
    ElMessage.success('添加成功')
    getGroupInfo(() => linkTableRef.value?.queryPage())
  } else {
    ElMessage.error(res1?.data.message)
  }
  isAddGroup.value = false
  addGroupLoading.value = false
}
// 删除分组
const deleteGroup = (gid) => {
  // 删除分组会把组内全部短链接移入回收站，属于破坏性操作，删除前需二次确认
  ElMessageBox.confirm('删除后，该分组内的全部短链接将移入回收站，短链接将无法再访问。确定删除该分组吗？', '删除分组', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      const res = await API.group.deleteGroup({ gid })
      selectedIndex.value = 0
      if (res.data.success) {
        ElMessage.success('删除成功')
        getGroupInfo(() => linkTableRef.value?.queryPage())
      } else {
        ElMessage.error(res.data.message)
      }
    })
    .catch(() => { })
}
// 编辑分组
const isEditGroup = ref(false)
const editGroupName = ref()
const editGid = ref('')
const editGroupLoading = ref(false)
// 点击编辑按钮，出现编辑弹框
const showEditGroup = (gid, name) => {
  editGid.value = gid
  editGroupName.value = name
  isEditGroup.value = true
}
// 编辑分组标题
const editGroup = async () => {
  editGroupLoading.value = true
  const res = await API.group.editGroup({ gid: editGid.value, name: editGroupName.value })
  if (res.data.success) {
    ElMessage.success('编辑成功')
    getGroupInfo(() => linkTableRef.value?.queryPage())
  } else {
    ElMessage.error('编辑失败')
  }
  isEditGroup.value = false
  editGroupLoading.value = false
}
// 创建短链
const isAddSmallLink = ref(false)
const isAddSmallLinks = ref(false)
const quickUrl = ref(null)
// 快捷创建：带上链接打开创建弹框，由 CreateLink 预填到跳转链接输入框
const openQuickCreate = (url) => {
  quickUrl.value = url
  isAddSmallLink.value = true
}
// 关闭新建短链接弹窗
const addLink = () => {
  isAddSmallLink.value = false
  isAddSmallLinks.value = false
}
// 新建批量新建短链接弹窗
const cancelAddLink = () => {
  isAddSmallLink.value = false
  isAddSmallLinks.value = false
}
// 添加弹窗关闭后重新请求一下页面数据
const afterAddLink = () => {
  setTimeout(() => {
    getGroupInfo(() => linkTableRef.value?.queryPage()) // 重新请求数据
    // 按钮重新恢复可点击的样式
    document.querySelector('.addButton') && document.querySelector('.addButton').blur()
  }, 0)
  // 快捷创建的预填链接一次性生效
  quickUrl.value = null
  if (createLink1Ref.value) {
    createLink1Ref.value.initFormData()
  }
  if (createLink2Ref.value) {
    createLink2Ref.value.initFormData()
  }
}
const form = reactive({})
// 旧实现中该值实际未定义（label 自适应宽度），保持同等表现
const formLabelWidth = 'auto'

// 分组面板宽度可调：拖拽手柄限位调整，双击恢复默认，localStorage 记忆用户偏好
const GROUP_WIDTH_KEY = 'group-panel-width'
const GROUP_MIN_WIDTH = 200
const GROUP_MAX_WIDTH = 400
const GROUP_DEFAULT_WIDTH = 240
const savedGroupWidth = parseInt(localStorage.getItem(GROUP_WIDTH_KEY), 10)
const groupWidth = ref(
  savedGroupWidth >= GROUP_MIN_WIDTH && savedGroupWidth <= GROUP_MAX_WIDTH ? savedGroupWidth : GROUP_DEFAULT_WIDTH
)
const isResizing = ref(false)
const startResize = (e) => {
  e.preventDefault()
  isResizing.value = true
  const startX = e.clientX
  const startWidth = groupWidth.value
  const onMove = (ev) => {
    groupWidth.value = Math.min(GROUP_MAX_WIDTH, Math.max(GROUP_MIN_WIDTH, startWidth + (ev.clientX - startX)))
  }
  const onUp = () => {
    isResizing.value = false
    localStorage.setItem(GROUP_WIDTH_KEY, String(groupWidth.value))
    document.body.style.cursor = ''
    document.body.style.userSelect = ''
    window.removeEventListener('mousemove', onMove)
    window.removeEventListener('mouseup', onUp)
  }
  // 拖拽期间禁用文本选中，避免鼠标划过内容产生反选
  document.body.style.cursor = 'col-resize'
  document.body.style.userSelect = 'none'
  window.addEventListener('mousemove', onMove)
  window.addEventListener('mouseup', onUp)
}
const resetGroupWidth = () => {
  groupWidth.value = GROUP_DEFAULT_WIDTH
  localStorage.setItem(GROUP_WIDTH_KEY, String(GROUP_DEFAULT_WIDTH))
}
</script>

<style lang="scss" scoped>
.my-space {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: var(--spacing-md) var(--spacing-lg) 0;
  overflow: hidden;
}

.body-box {
  flex: 1;
  min-height: 0;
  display: flex;
}

// 分组面板与内容区之间的调宽手柄（自身占位即原 gap 间距，视觉间隔不变）
.resize-handle {
  width: var(--spacing-md);
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: col-resize;
  border-radius: var(--radius-small);

  &::before {
    content: '';
    width: 4px;
    height: 36px;
    border-radius: 2px;
    background: var(--border-primary);
    transition: all var(--animation-fast) var(--ease-out);
  }

  &:hover::before {
    background: var(--el-color-primary-light-5);
    height: 56px;
  }
}

// 拖拽进行中：手柄高亮反馈
.body-box.resizing .resize-handle::before {
  background: var(--el-color-primary);
  height: 56px;
}

.content-box {
  flex: 1;
  min-width: 0;
  height: 100%;
}

.demo-tabs>.el-tabs__content {
  font-size: 32px;
  font-weight: 600;
}

// tab 标签（图标+文字）用 flex 垂直居中：行内 vertical-align:middle 对 inline-block 图标盒
// 与文本的基准不一致，会使内容偏离激活色块（chip）的垂直中心
.demo-tabs .custom-tabs-label {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  vertical-align: middle;
}

// 激活色块打在 el-tabs__item 整体背景上，EP 默认对首个 tab 移除左内边距
// （padding: 0 20px 0 0），文字组因此贴向色块左缘——恢复对称内边距使其水平居中
// （EP 的 .el-tabs--top>.el-tabs__header .el-tabs__item:nth-child(2) 特异性更高，需 !important 收口）
.demo-tabs {
  :deep(.el-tabs__item) {
    padding: 0 16px !important;
  }
}
</style>
