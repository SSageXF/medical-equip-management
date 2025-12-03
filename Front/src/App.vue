<template>
  <!-- <div style="padding: 20px; border-bottom: 1px solid #eee; background: #f9f9f9;">
    <h3 style="margin-bottom: 15px; color: #333;">接口测试工具</h3>

    <div style="margin-bottom: 10px;">
      <h4>管理员功能</h4>
      <button @click="testCheckAllCount" style="margin-right: 8px;">测试「查看所有账号」</button>
      <button @click="testAddCount" style="margin-right: 8px;">测试「新增账号」</button>
      <button @click="testDeleteCount" style="margin-right: 8px;">测试「删除账号」</button>
      <button @click="testChangePassword" style="margin-right: 8px;">测试「修改密码」</button>
    </div>

    <div>
      <h4>数据输入员功能</h4>
      <button @click="testAddStandard" style="margin-right: 8px;">测试「新增标准」</button>
      <button @click="testChangeStandard" style="margin-right: 8px;">测试「修改标准」</button>
      <button @click="testGetErrorMessages" style="margin-right: 8px;">测试「获取报错信息」</button>
      <button @click="testSendErrorMessage" style="margin-right: 8px;">测试「发送报错信息」</button>
    </div>
  </div> -->

  <router-view style="padding: 20px;" />
</template>

<script setup>
import { 
  checkAllCount, addCount, deleteCount, changePassword,
  addStandard, changeStandard, getErrorMessages, sendErrorMessage
} from './api/user'

// -------------------------- 管理员功能测试 --------------------------
// 1. 查看所有账号
const testCheckAllCount = async () => {
  try {
    const res = await checkAllCount()
    alert(`✅ 查看成功！共${res.counts.length}个账号\n${res.counts.map(i => `${i.user_name}（角色：${i.role}）`).join('\n')}`)
  } catch (e) { /* 错误由request.js处理 */ }
}

// 2. 新增账号
const testAddCount = async () => {
  try {
    // 使用准备好的测试数据
    const res = await addCount('test001', '123456', 0)
    alert(`✅ 新增账号成功！提示：${res.message}`)
  } catch (e) { /* 错误由request.js处理 */ }
}

// 3. 删除账号（需先新增test001）
const testDeleteCount = async () => {
  try {
    const res = await deleteCount('test001')
    alert(`✅ 删除账号成功！提示：${res.message}`)
  } catch (e) { /* 错误由request.js处理 */ }
}

// 4. 修改密码（需先新增test001）
const testChangePassword = async () => {
  try {
    const res = await changePassword('test001', '654321')
    alert(`✅ 修改密码成功！提示：${res.message}`)
  } catch (e) { /* 错误由request.js处理 */ }
}

// -------------------------- 数据输入员功能测试 --------------------------
// 5. 新增标准
const testAddStandard = async () => {
  try {
    const res = await addStandard(
      'GB 15811-2020',
      '测试标准',
      [{ appendix_id: 1, appendix_data: '测试附录内容' }]
    )
    alert(`✅ 新增标准成功！提示：${res.message}`)
  } catch (e) { /* 错误由request.js处理 */ }
}

// 6. 修改标准（需先新增GB 15811-2020）
const testChangeStandard = async () => {
  try {
    const res = await changeStandard(
      'GB 15811-2020',
      1,
      '修改后的附录内容'
    )
    alert(`✅ 修改标准成功！提示：${res.message}`)
  } catch (e) { /* 错误由request.js处理 */ }
}

// 7. 获取报错信息
const testGetErrorMessages = async () => {
  try {
    const res = await getErrorMessages()
    alert(`✅ 获取报错信息成功！共${res.error_messages.length}条`)
  } catch (e) { /* 错误由request.js处理 */ }
}

// 8. 发送报错信息
const testSendErrorMessage = async () => {
  try {
    const res = await sendErrorMessage(
      'GB 15811-2020',
      '测试报错信息'
    )
    alert(`✅ 发送报错信息成功！提示：${res.message}`)
  } catch (e) { /* 错误由request.js处理 */ }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Microsoft YaHei', sans-serif;
}
button {
  background: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  transition: background 0.2s;
}
button:hover {
  background: #359469;
}
</style>