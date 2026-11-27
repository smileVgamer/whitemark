// import.meta.glob + eager 等价于旧 globEager 写法（Vite 4 已弃用、Vite 5 移除）
const req = import.meta.glob('./modules/*.js', { eager: true })
const api = {}
for (const key in req) {
  const name = key.replace(/^\.\/modules\/(.*)\.\w+$/, '$1') // 取文件名
  const value = req[key] // 取文件的内容
  api[name] = value.default // 赋值
}
const API = api

export default API
