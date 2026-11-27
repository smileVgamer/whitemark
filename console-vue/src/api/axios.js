import axios from 'axios'
import { ElMessage } from 'element-plus'
import {getToken, removeKey, removeUsername} from '@/core/auth.js'
import {isNotEmpty} from '@/utils/plugins.js'
import router from "@/router";

const baseURL = '/api/short-link/admin/v1'
// 创建实例
const http = axios.create({
    // api 代理为服务器请求地址
    baseURL: baseURL,
    timeout: 15000
})
// 请求拦截 -->在请求发送之前做一些事情
http.interceptors.request.use(
    (config) => {
        // satoken 为 Sa-Token 的 token-name，与后端网关/服务保持一致
        config.headers.satoken = isNotEmpty(getToken()) ? getToken() : ''
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)
// 响应拦截 -->在返回结果之前做一些事情
http.interceptors.response.use(
    (res) => {
        if (res.status === 200) {
            // 请求成功对响应数据做处理，此处返回的数据是axios.then(res)中接收的数据
            // 业务失败同为 HTTP 200，由调用处按响应体 code 判定
            return Promise.resolve(res)
        }
        return Promise.reject(res)
    },
    (err) => {
        // 在请求错误时要做的事儿
        // 此处返回的数据是axios.catch(err)中接收的数据
        if (err.response) {
            if (err.response.status === 401) {
                // 会话缺失或已过期：清理本地登录态并统一跳转登录页
                removeKey()
                removeUsername()
                localStorage.removeItem('token')
                localStorage.removeItem('username')
                if (router.currentRoute.value.path !== '/login') {
                    router.push('/login')
                }
            }
        } else {
            // 超时、断网等场景没有 response，给出统一提示
            ElMessage.error('网络异常或请求超时，请稍后重试')
        }
        return Promise.reject(err)
    }
)
export default http
