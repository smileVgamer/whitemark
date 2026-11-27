// 通用工具函数：仅保留全项目实际引用的三个函数
export const isNotEmpty = (value) => {
  // eslint-disable-next-line eqeqeq
  return value && value != 'undefined' && value != 'null'
}

//获取今日日期函数   2023-11-12 23:59:59
export function getTodayFormatDate() {
  let date = new Date(new Date().getTime()),
    year = date.getFullYear(), //获取完整的年份(4位)
    month = date.getMonth() + 1, //获取当前月份(0-11,0代表1月)
    strDate = date.getDate() // 获取当前日(1-31)
  if (month < 10) month = `0${month}` // 如果月份是个位数,在前面补0
  if (strDate < 10) strDate = `0${strDate}` // 如果日是个位数,在前面补0

  return `${year}-${month}-${strDate}` + ' 23:59:59'
}
// 获取上周的日期   2023-11-12 00:00:00
export function getLastWeekFormatDate() {
  let nextWeekDate = new Date(new Date().getTime() - 6 * 24 * 60 * 60 * 1000),
    year = nextWeekDate.getFullYear(), //获取完整的年份(4位)
    month = nextWeekDate.getMonth() + 1, //获取当前月份(0-11,0代表1月)
    strDate = nextWeekDate.getDate() // 获取当前日(1-31)
  if (month < 10) month = `0${month}` // 如果月份是个位数,在前面补0
  if (strDate < 10) strDate = `0${strDate}` // 如果日是个位数,在前面补0

  return `${year}-${month}-${strDate}` + ' 00:00:00'
}
