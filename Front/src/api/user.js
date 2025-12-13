// src/api/user.js
import request from './request'

// -------------------------- 管理员功能模块 --------------------------
// 1. 查看所有账号
export function checkAllCount() {
  return request({ url: '/checkCount/checkCount', method: 'get' })
}

// 2. 新增账号
export function addCount(user_id, password, role) {
  return request({
    url: '/addCount/addCount',
    method: 'post',
    data: { user_id, password, role }
  })
}

// 3. 删除账号
export function deleteCount(user_id) {
  return request({
    url: '/deleteCount/deleteCount',
    method: 'post',
    data: { user_id }
  })
}

// 4. 修改密码
export function changePassword(user_id, new_password) {
  return request({
    url: '/changePassword/changePassword',
    method: 'post',
    data: { user_id, new_password }
  })
}

// -------------------------- 数据输入员功能模块 --------------------------
// 5. 新增标准
export function addStandard(standard_no, standard_name, appendices) {
  return request({
    url: '/api/addStandard',
    method: 'post',
    data: { standard_no, standard_name, appendices }
  })
}

// 6. 修改标准
export function changeStandard(standard_no, appendix_id, appendix_data) {
  return request({
    url: '/api/changeStandard',
    method: 'post',
    data: { standard_no, appendix_id, appendix_data }
  })
}

// 7. 获取报错信息
export function getErrorMessages() {
  return request({
    url: '/get_error_messages/get_error_messages',
    method: 'post'
  })
}

// 8. 发送报错信息
export function sendErrorMessage(standard_no, error_desc) {
  return request({
    url: '/send_error_message/send_error_message',
    method: 'post',
    data: { standard_no, error_desc }
  })
}