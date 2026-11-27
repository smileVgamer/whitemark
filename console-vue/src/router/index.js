import { createRouter, createWebHistory } from 'vue-router'
import { isNotEmpty } from '@/utils/plugins'
import { setToken, setUsername } from '@/core/auth' // 验权
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      // 产品介绍页：免登录；已登录访问时由守卫跳转工作台
      path: '/',
      name: 'IntroIndex',
      component: () => import('@/views/intro/IntroIndex.vue'),
      meta: { title: '首页' }
    },
    {
      path: '/login',
      name: 'LoginIndex',
      component: () => import('@/views/login/LoginIndex.vue')
    },
    {
      path: '/home',
      name: 'LayoutIndex',
      redirect: '/home/space',
      component: () => import('@/views/home/HomeIndex.vue'),
      children: [
        {
          // 前面不能加/
          path: 'space',
          name: 'MySpace',
          component: () => import('@/views/mySpace/MySpaceIndex.vue'),
          meta: { title: '短链接管理' }
        },
        {
          path: 'recycleBin',
          name: 'RecycleBin',
          component: () => import('@/views/recycleBin/RecycleBinIndex.vue'),
          meta: { title: '回收站' }
        },
        {
          path: 'account',
          name: 'Mine',
          component: () => import('@/views/mine/MineIndex.vue'),
          meta: { title: '个人中心' }
        }
      ]
    },
    {
      // 404 兜底路由，必须保持在路由表末尾
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/notFound/NotFoundIndex.vue'),
      meta: { title: '页面不存在' }
    }
  ]
})

// eslint-disable-next-line no-unused-vars
router.beforeEach(async (to, from, next) => {
  // localStorage 为登录态存储源，同步至 Cookies 供 axios 读取 satoken 请求头
  const token = localStorage.getItem('token')
  if (isNotEmpty(token)) {
    setToken(token)
    setUsername(localStorage.getItem('username'))
  }
  if (to.path === '/' && isNotEmpty(token)) {
    // 已登录访问介绍页直接进入工作台
    next('/home')
    return
  }
  if (to.path === '/' || to.path === '/login') {
    // 介绍页与登录页免登录放行
    next()
    return
  }
  if (isNotEmpty(token)) {
    next()
  } else {
    next('/login')
  }
})

export default router
