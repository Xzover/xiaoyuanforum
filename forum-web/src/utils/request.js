import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器 - 携带token
request.interceptors.request.use(
  config => {
    const user = localStorage.getItem('user')
    if (user) {
      const userData = JSON.parse(user)
      if (userData.token) {
        config.headers['token'] = userData.token
      }
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 统一处理错误
request.interceptors.response.use(
  response => {
    const res = response.data
    // 文件下载等非JSON响应直接返回
    if (typeof res === 'string' || res instanceof Blob) {
      return res
    }
    if (res.code === '401') {
      ElMessage.error(res.msg || '登录已过期，请重新登录')
      localStorage.removeItem('user')
      router.push('/login')
      return Promise.reject(new Error(res.msg))
    }
    if (res.code !== '200') {
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg))
    }
    return res
  },
  error => {
    ElMessage.error('网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
