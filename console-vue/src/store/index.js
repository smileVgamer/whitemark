import { createStore } from 'vuex'

// 创建一个新的 store 实例
const store = createStore({
  state() {
    return {
      // 创建短链使用的默认短链域名，取自 .env.* 中的 VITE_SHORT_LINK_DOMAIN
      domain: import.meta.env.VITE_SHORT_LINK_DOMAIN || ''
    }
  }
})

export default store
