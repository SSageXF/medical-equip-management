// src/api/request.js
import axios from 'axios'


const IS_MOCK = false // 设置为 true 开启纯前端模式，不依赖后端


// 模拟用户数据库（用于旧密码验证）
const MOCK_USERS = {
  'admin': { user_id: 'admin', password: '123456', role: 1 },
  'input_user': { user_id: 'input_user', password: '123456', role: 2 },
  'business_user': { user_id: 'business_user', password: '123456', role: 3 },
  'quality_user': { user_id: 'quality_user', password: '123456', role: 4 },
  'device_user': { user_id: 'device_user', password: '123456', role: 5 },
  'lab_user': { user_id: 'lab_user', password: '123456', role: 6 }
}

// Mock 数据定义
const MOCK_DATA = {
  '/checkCount/checkCount': {
    code: 200,
    message: '获取成功',
    counts: [
      { user_name: 'admin', role: 1, user_id: 'admin' },
      { user_name: 'input_user', role: 2, user_id: 'user001' },
      { user_name: 'business_user', role: 3, user_id: 'user002' },
      { user_name: 'quality_user', role: 4, user_id: 'user003' },
      { user_name: 'device_user', role: 5, user_id: 'user004' },
      { user_name: 'lab_user', role: 6, user_id: 'user005' }
    ]
  },
  '/addCount/addCount': { code: 200, message: '模拟新增账号成功' },
  '/deleteCount/deleteCount': { code: 200, message: '模拟删除账号成功' },
  '/changePassword/changePassword': { code: 200, message: '模拟修改密码成功' },
  '/api/addStandard': { code: 200, message: '模拟新增标准成功' },
  '/api/changeStandard': { code: 200, message: '模拟修改标准成功' },
  '/get_error_messages/get_error_messages': {
    code: 200,
    message: '获取成功',
    error_messages: [
      { id: 1, standard_no: 'GB 15811-2020', error_desc: '模拟报错信息1', create_time: '2023-10-01' },
      { id: 2, standard_no: 'GB/T 12345-2019', error_desc: '模拟报错信息2', create_time: '2023-10-02' }
    ]
  },
<<<<<<< HEAD

=======
>>>>>>> 9f7819b07994cc4ce20b0a5a7d182eab649e69f5
  '/send_error_message/send_error_message': { code: 200, message: '模拟发送报错信息成功' }
}
// =====================================================

// 创建axios实例（匹配Vite代理的基础路径）
const service = axios.create({
  baseURL: '/api', // 与后端API基础路径一致
  timeout: 5000,
  headers: { 'Content-Type': 'application/json' }
})

// 注入 Mock Adapter
if (IS_MOCK) {
  service.defaults.adapter = async (config) => {
    console.log(`[Mock Request] ${config.method.toUpperCase()} ${config.url}`, config.data || '')
    
    // 模拟网络延迟
    await new Promise(resolve => setTimeout(resolve, 300))

    let responseData = { code: 404, message: '未找到Mock数据' }
    
    // 特殊处理：修改密码请求 - 需要验证旧密码
    if (config.url.includes('/user/password') && config.method === 'post') {
      // ... (existing password logic) ...
      const { Old_password, New_password } = config.data || {}
      const currentUser = localStorage.getItem('userInfo')
      
      if (!currentUser) {
        return {
          data: { code: 401, message: '请先登录' },
          status: 200,
          statusText: 'OK',
          headers: {},
          config,
          request: {}
        }
      }

      const user = JSON.parse(currentUser)
      const mockUser = MOCK_USERS[user.user_name]

      // 验证旧密码
      if (!mockUser || mockUser.password !== Old_password) {
        return {
          data: { code: 401, message: '旧密码错误' },
          status: 200,
          statusText: 'OK',
          headers: {},
          config,
          request: {}
        }
      }

      // 验证新密码是否与旧密码相同
      if (Old_password === New_password) {
        return {
          data: { code: 400, message: '新密码不能与旧密码相同' },
          status: 200,
          statusText: 'OK',
          headers: {},
          config,
          request: {}
        }
      }

      // 密码修改成功，更新模拟数据库
      mockUser.password = New_password
      responseData = { code: 200, message: '密码修改成功' }
    } else if (config.url.includes('/api/excel/upload')) {
      // 模拟上传接口
      responseData = { code: 200, message: '上传成功' }
    } else if (config.url.includes('/api/excel/update')) {
      // 模拟更新接口
      responseData = { code: 200, message: '更新成功' }
    } else {
      // 简单匹配逻辑：检查 URL 是否包含 Key
      for (const key in MOCK_DATA) {
        if (config.url.includes(key)) {
          responseData = MOCK_DATA[key]
          break
        }
      }
    }

    return {
      data: responseData,
      status: 200,
      statusText: 'OK',
      headers: {},
      config,
      request: {}
    }
  }
}

// 请求拦截器（可选：后续加Token用）
service.interceptors.request.use(
  (config) => {
    // 登录后可添加Token：
    // const token = localStorage.getItem('token')
    // if (token) config.headers.Authorization = `Bearer ${token}`
    return config
  },
  (error) => {
    console.error('请求发送失败：', error)
    alert(`请求失败：${error.message}`)
    return Promise.reject(error)
  }
)

// 响应拦截器（完全匹配你的接口设计）
// 在request.js的响应拦截器中，修改错误提示部分：
service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      // 增加兜底值，若res.message不存在则显示“未知错误”
      const errorMsg = res.message || '未知错误'
      alert(`接口失败：${errorMsg}`)
      return Promise.reject(res)
    }
  },
  (error) => {
    let errorMsg = '接口调用失败'
    if (error.response) {
      // 同样增加兜底值
      errorMsg = error.response.data.message || `HTTP错误：${error.response.status}`
    } else {
      errorMsg = error.message
    }
    alert(`调用失败：${errorMsg}`)
    console.error('错误详情：', error)
    return Promise.reject(error)
  }
)

// 默认导出（确保user.js能导入）
export default service