import { ref, reactive, getCurrentInstance } from 'vue'
import { getTodayFormatDate, getLastWeekFormatDate } from '@/utils/plugins.js'

// 图表弹框的查询逻辑：分组图表与单链图表共用，供短链接管理与回收站两个页面复用
export function useCharts() {
  const { proxy } = getCurrentInstance()
  const API = proxy.$API
  const chartsInfoRef = ref()
  const chartsInfoTitle = ref()
  const chartsInfo = ref()
  const tableInfo = ref()
  // 查看图表的时候传过去展示的，没什么用
  const nums = ref(0)
  const favicon1 = ref()
  const originUrl1 = ref()
  // 打开的图表是分组（true为分组）的还是单链的
  const isGroup = ref(false)
  const tableFullShortUrl = ref()
  const tableGid = ref()
  const statsFormData = reactive({
    endDate: getTodayFormatDate(),
    startDate: getLastWeekFormatDate(),
    size: 10,
    current: 1
  })
  const initStatsFormData = () => {
    statsFormData.endDate = getTodayFormatDate()
    statsFormData.startDate = getLastWeekFormatDate()
  }
  const visitLink = {
    fullShortUrl: '',
    gid: ''
  }
  // 点击查看数据图表
  const chartsVisible = async (rowInfo, dateList) => {
    chartsInfoTitle.value = rowInfo?.describe
    // 如果传入的group为true的话就查询分组的数据，如果没传就查询单链的数据
    const { fullShortUrl, gid, group, originUrl, favicon, enableStatus } = rowInfo
    originUrl1.value = originUrl
    favicon1.value = favicon
    isGroup.value = group
    tableFullShortUrl.value = fullShortUrl
    tableGid.value = gid
    // 后续修改时间的时候拿去用
    visitLink.fullShortUrl = fullShortUrl
    visitLink.gid = gid
    chartsInfoRef?.value.isVisible()
    // 如果没有时间传值，就默认查找过去一周的数据
    if (!dateList) {
      initStatsFormData()
    } else {
      // 否则就按照传过来的数据去请求数据
      statsFormData.startDate = dateList?.[0] + ' 00:00:00'
      statsFormData.endDate = dateList?.[1] + ' 23:59:59'
    }
    let res = null
    let tableRes = null
    if (group) {
      res = await API.group.queryGroupStats({ ...statsFormData, fullShortUrl, gid })
      tableRes = await API.group.queryGroupTable({ gid, ...statsFormData })
    } else {
      res = await API.smallLinkPage.queryLinkStats({ ...statsFormData, fullShortUrl, gid, enableStatus })
      tableRes = await API.smallLinkPage.queryLinkTable({ gid, fullShortUrl, ...statsFormData, enableStatus })
    }
    tableInfo.value = tableRes
    chartsInfo.value = res?.data?.data
  }
  // 图表修改时间后重新请求数
  const changeTimeData = async (rowInfo, dateList) => {
    const { fullShortUrl, gid } = rowInfo
    visitLink.fullShortUrl = fullShortUrl
    visitLink.gid = gid
    if (!dateList) {
      initStatsFormData()
    } else {
      // 否则就按照传过来的数据去请求数据
      statsFormData.startDate = dateList?.[0] + ' 00:00:00'
      statsFormData.endDate = dateList?.[1] + ' 23:59:59'
    }
    let res = null
    let tableRes = null
    // 判断是分组还是单个短链接
    if (isGroup.value) {
      res = await API.group.queryGroupStats({ ...statsFormData, fullShortUrl, gid })
      tableRes = await API.group.queryGroupTable({ gid, ...statsFormData })
    } else {
      res = await API.smallLinkPage.queryLinkStats({ ...statsFormData, fullShortUrl, gid })
      tableRes = await API.smallLinkPage.queryLinkTable({ gid, fullShortUrl, ...statsFormData })
    }
    tableInfo.value = tableRes
    chartsInfo.value = res?.data?.data
  }
  // 修改时间
  const changeTime = (dateList) => {
    changeTimeData(visitLink, dateList)
  }
  // 修改页码信息
  const changePage = async (page) => {
    const { current, size } = page
    statsFormData.current = current ?? 1
    statsFormData.size = size ?? 10
    let tableRes = null
    // 判断是分组还是单个短链接
    if (isGroup.value) {
      tableRes = await API.group.queryGroupTable({ gid: tableGid.value, ...statsFormData })
    } else {
      tableRes = await API.smallLinkPage.queryLinkTable({
        gid: tableGid.value,
        fullShortUrl: tableFullShortUrl.value,
        ...statsFormData
      })
    }
    tableInfo.value = tableRes
  }
  return {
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
  }
}
