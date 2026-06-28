import axios from 'axios'

// 创建axios实例
const api = axios.create({
  baseURL: '/api', // 通过vite代理配置访问后端API
  timeout: 60000
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 对于文件上传，如果data是FormData，确保不设置Content-Type
    if (config.data instanceof FormData) {
      // 删除默认的Content-Type，让浏览器自动设置正确的multipart/form-data类型
      delete config.headers['Content-Type'];
    }
    // 可以在这里添加认证token等
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

export default api