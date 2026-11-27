import { ref, watch, onBeforeUnmount } from 'vue'

/**
 * 数字滚动（requestAnimationFrame + cubic ease-out）
 *
 * 典型用法：统计弹窗中 PV/UV/UIP 等汇总数字从旧值平滑滚动到新值，
 * 数据刷新（切换链接/日期区间）时自动重新滚动。
 *
 * @param {import('vue').Ref<number>} source 目标数值的响应式引用
 * @param {{ duration?: number }} [options] duration 单次滚动时长（毫秒），默认 900
 * @returns {import('vue').Ref<number>} 平滑滚动中的展示值（四舍五入取整）
 */
export function useCountUp(source, { duration = 900 } = {}) {
  const display = ref(0)
  let rafId = null

  const animate = (from, to) => {
    if (rafId) cancelAnimationFrame(rafId)
    // 非法值直接归零，避免 NaN 渲染到界面
    if (!Number.isFinite(to)) {
      display.value = 0
      return
    }
    if (from === to) {
      display.value = to
      return
    }
    const start = performance.now()
    const tick = (now) => {
      const p = Math.min((now - start) / duration, 1)
      // cubic ease-out：起步快、收尾缓，数字滚动的自然观感
      const eased = 1 - Math.pow(1 - p, 3)
      display.value = Math.round(from + (to - from) * eased)
      rafId = p < 1 ? requestAnimationFrame(tick) : null
    }
    rafId = requestAnimationFrame(tick)
  }

  watch(
    source,
    (to, from) => animate(Number(from) || 0, Number(to) || 0),
    { immediate: true }
  )

  onBeforeUnmount(() => {
    if (rafId) cancelAnimationFrame(rafId)
  })

  return display
}
