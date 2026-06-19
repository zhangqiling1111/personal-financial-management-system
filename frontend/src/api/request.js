import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    // 调试日志
    console.log(`[API Request] ${config.method.toUpperCase()} ${config.url}`, {
      headers: config.headers,
      data: config.data
    })
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    console.log(`[API Response] ${response.status}`, response.data)
    
    // 处理不同的响应格式
    const data = response.data
    
    // 如果后端返回的是标准格式 {code: 0, data: {...}} 或 {code: 0, message: "...", data: {...}}
    if (data && typeof data === 'object' && 'code' in data) {
      // 如果code为0表示成功，返回data字段
      if (data.code === 0) {
        return data.data || data
      }
      // 否则返回整个对象，让业务层处理
      return data
    }
    
    // 如果后端直接返回数据，直接返回
    return data
  },
  error => {
    console.error('[API Error]', {
      status: error.response?.status,
      statusText: error.response?.statusText,
      data: error.response?.data,
      message: error.message,
      request: error.request ? '请求已发出' : '请求未发出'
    })
    
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
      ElMessage.error('登录已过期，请重新登录')
    } else if (error.response?.status === 400) {
      // 400错误可能是业务错误，显示后端返回的错误信息
      let errorMessage = '请求参数错误'
      if (error.response?.data) {
        if (typeof error.response.data === 'string') {
          errorMessage = error.response.data
        } else if (error.response.data.message) {
          errorMessage = error.response.data.message
        } else {
          errorMessage = JSON.stringify(error.response.data)
        }
      }
      ElMessage.error(errorMessage)
      console.error('400错误详情:', error.response.data)
    } else if (error.response) {
      // 其他HTTP错误
      ElMessage.error(error.response?.data?.message || error.response?.data || '请求失败')
    } else if (error.request) {
      // 请求已发出但没有收到响应（可能是后端未启动）
      ElMessage.error('无法连接到服务器，请检查后端服务是否启动')
    } else {
      // 其他错误
      ElMessage.error(error.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

export default request

