<template>
  <div class="change-password-container">
    <div class="change-password-card">
      <h2 class="card-title">修改密码</h2>
      
      <!-- 修改密码表单 -->
      <form class="password-form" @submit.prevent="handleUpdatePassword">
        <!-- 旧密码 -->
        <div class="form-group">
          <label for="oldPassword" class="form-label">旧密码</label>
          <input
            type="password"
            id="oldPassword"
            v-model="passwordForm.Old_password"
            class="form-input"
            placeholder="请输入旧密码"
            required
          >
        </div>
        
        <!-- 新密码 -->
        <div class="form-group">
          <label for="newPassword" class="form-label">新密码</label>
          <input
            type="password"
            id="newPassword"
            v-model="passwordForm.New_password"
            class="form-input"
            placeholder="请输入新密码（至少6位）"
            required
            minlength="6"
          >
        </div>
        
        <!-- 确认新密码 -->
        <div class="form-group">
          <label for="confirmPassword" class="form-label">确认新密码</label>
          <input
            type="password"
            id="confirmPassword"
            v-model="confirmPassword"
            class="form-input"
            placeholder="请再次输入新密码"
            required
            minlength="6"
          >
          <p class="error-text" v-if="confirmError">{{ confirmError }}</p>
        </div>
        
        <!-- 全局错误提示 -->
        <p class="global-error" v-if="errorMsg">{{ errorMsg }}</p>
        <!-- 成功提示 -->
        <p class="success-text" v-if="successMsg">{{ successMsg }}</p>
        
        <!-- 按钮区 -->
        <div class="btn-group">
          <button type="button" class="cancel-btn" @click="handleCancel">
            取消
          </button>
          <button type="submit" class="submit-btn" :disabled="isLoading">
            <span v-if="isLoading">提交中...</span>
            <span v-else>确认修改</span>
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/utils/request'; // 复用Axios封装

// 路由实例（用于取消时返回主页）
const router = useRouter();

// 表单数据（参数名与后端接口严格一致：Old_password、New_password）
const passwordForm = reactive({
  Old_password: '',
  New_password: ''
});

// 确认新密码（前端二次校验）
const confirmPassword = ref('');
const confirmError = ref('');
const errorMsg = ref(''); // 接口返回的错误信息
const successMsg = ref(''); // 成功提示
const isLoading = ref(false); // 提交加载状态

// 监听确认密码，实时校验新密码一致性
watch([() => passwordForm.New_password, confirmPassword], ([newPwd, confirmPwd]) => {
  if (confirmPwd && newPwd !== confirmPwd) {
    confirmError.value = '两次输入的新密码不一致';
  } else {
    confirmError.value = '';
  }
});

// 处理修改密码（调用后端接口）
const handleUpdatePassword = async () => {
  try {
    isLoading.value = true;
    errorMsg.value = '';
    successMsg.value = '';

    // 1. 前端预校验：新密码一致性
    if (passwordForm.New_password !== confirmPassword.value) {
      confirmError.value = '两次输入的新密码不一致';
      isLoading.value = false;
      return;
    }

    // 2. 调用后端修改密码接口（路径与后端一致：/user/password）
    const response = await request.post('/user/password', passwordForm);

    // 3. 处理接口响应（对接后端返回格式）
    if (response.code === 200) {
      successMsg.value = response.message || '密码修改成功';
      // 清空表单（防止重复提交）
      passwordForm.Old_password = '';
      passwordForm.New_password = '';
      confirmPassword.value = '';
      // 3秒后自动返回主页
      setTimeout(() => {
        router.push('/home');
      }, 3000);
    } else {
      // 后端返回的错误（如旧密码错误、新密码与原密码相同）
      errorMsg.value = response.message || '修改失败，请重试';
    }

  } catch (error) {
    // 网络错误或后端500异常
    errorMsg.value = error.response?.data?.message || '网络错误，请稍后重试';
  } finally {
    isLoading.value = false;
  }
};

// 取消修改：返回主页
const handleCancel = () => {
  router.push('/home');
};
</script>

<style scoped>
/* 修改密码容器：全屏居中 */
.change-password-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
  padding: 20px;
}

/* 修改密码卡片 */
.change-password-card {
  width: 100%;
  max-width: 450px;
  background-color: #fff;
  border-radius: 8px;
  padding: 40px 35px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

/* 卡片标题 */
.card-title {
  font-size: 22px;
  color: #1a1a1a;
  text-align: center;
  margin-bottom: 30px;
  font-weight: 600;
}

/* 表单组 */
.form-group {
  margin-bottom: 22px;
}

.form-label {
  display: block;
  color: #333;
  font-size: 14px;
  margin-bottom: 8px;
  font-weight: 500;
}

.form-input {
  width: 100%;
  height: 45px;
  padding: 0 15px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 15px;
  transition: border-color 0.3s;
}

.form-input:focus {
  outline: none;
  border-color: #4d7cff;
  box-shadow: 0 0 0 2px rgba(77, 124, 255, 0.2);
}

/* 确认密码错误提示 */
.error-text {
  color: #ff4d4d;
  font-size: 12px;
  margin-top: 6px;
}

/* 全局错误/成功提示 */
.global-error {
  color: #ff4d4d;
  font-size: 13px;
  text-align: center;
  margin: -10px 0 15px;
}

.success-text {
  color: #52c41a;
  font-size: 13px;
  text-align: center;
  margin: -10px 0 15px;
}

/* 按钮组 */
.btn-group {
  display: flex;
  gap: 15px;
  margin-top: 10px;
}

.cancel-btn {
  flex: 1;
  height: 45px;
  background-color: #f5f5f5;
  color: #333;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 15px;
}

.cancel-btn:hover {
  background-color: #e8e8e8;
}

.submit-btn {
  flex: 1;
  height: 45px;
  background-color: #003366;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 15px;
}

.submit-btn:hover {
  background-color: #004080;
}

.submit-btn:disabled {
  background-color: #999;
  cursor: not-allowed;
}
</style>