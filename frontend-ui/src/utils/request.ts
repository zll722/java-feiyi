import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建 axios 实例
const service = axios.create({
    baseURL: import.meta.env.VITE_APP_BASE_API || '',
    timeout: 10000 // 请求超时时间
})

// request 拦截器
service.interceptors.request.use(
    config => {
        // 从 localStorage 中获取 JWT Token
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['Authorization'] = 'Bearer ' + token
        }
        return config
    },
    error => {
        console.error('Request Error: ', error)
        return Promise.reject(error)
    }
)

// response 拦截器
service.interceptors.response.use(
    response => {
        const res = response.data
        // 与后端 Result<T> 统一结构 (code, message, data)
        if (res.code !== 200) {
            ElMessage({
                message: res.message || '系统错误',
                type: 'error',
                duration: 3 * 1000
            })

            // 401: Token 过期或未登录
            if (res.code === 401) {
                // 清除状态并跳转登录
                localStorage.removeItem('token')
                localStorage.removeItem('user')
                router.push('/login')
            }
            return Promise.reject(new Error(res.message || 'Error'))
        } else {
            return res.data
        }
    },
    error => {
        console.error('Response Error: ', error)
        ElMessage({
            message: error.message || '网络异常，请稍后再试',
            type: 'error',
            duration: 3 * 1000
        })
        return Promise.reject(error)
    }
)

export default service
