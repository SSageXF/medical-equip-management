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
import request from '@/utils/request';

// 路由实例（用于取消时返回主页）
const router = useRouter();

const getCurrentUserName = () => {
  try {
    const raw = localStorage.getItem('userInfo');
    if (!raw) return '';
    const info = JSON.parse(raw);
    return info?.user_name || info?.user_id || '';
  } catch {
    return '';
  }
};

// 表单数据（与 components/ChangePassword.vue 保持一致：user_name、Old_password、New_password）
const passwordForm = reactive({
  user_name: getCurrentUserName(),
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
    confirmError.value = '';

    // 与 components/ChangePassword.vue 一致：必须带 user_name（@RequestParam）
    if (!passwordForm.user_name || !String(passwordForm.user_name).trim()) {
      errorMsg.value = '未获取到登录用户信息，请重新登录';
      isLoading.value = false;
      return;
    }

    if (!String(passwordForm.Old_password || '').trim()) {
      errorMsg.value = '旧密码不能为空';
      isLoading.value = false;
      return;
    }

    if (!String(passwordForm.New_password || '').trim()) {
      errorMsg.value = '新密码不能为空';
      isLoading.value = false;
      return;
    }

    // 1. 前端预校验：新密码一致性
    if (passwordForm.New_password !== confirmPassword.value) {
      confirmError.value = '两次输入的新密码不一致';
      isLoading.value = false;
      return;
    }

    // 2. 与 components/ChangePassword.vue 一致：用 x-www-form-urlencoded 提交，满足 @RequestParam
    const params = new URLSearchParams();
    params.append('user_name', String(passwordForm.user_name));
    params.append('Old_password', String(passwordForm.Old_password));
    params.append('New_password', String(passwordForm.New_password));

    const response = await request.post('/api/user/password', params, {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    });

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
    // 与 components/ChangePassword.vue 一致的错误兜底
    let errorMessage = '修改密码失败，请检查网络连接或后端服务是否正常';
    if (error?.response?.data) {
      errorMessage = error.response.data?.message || errorMessage;
    } else if (error?.message) {
      errorMessage = error.message;
    }
    errorMsg.value = errorMessage;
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
  height: 44px;
  background-color: var(--md-sys-color-secondary-container, #dbe2f9);
  color: var(--md-sys-color-on-secondary-container, #0d1d39);
  border: none;
  border-radius: var(--shape-corner-full, 9999px);
  cursor: pointer;
  transition: background-color 0.2s ease;
  font-size: 15px;
  font-weight: 500;
}

.cancel-btn:hover {
  background-color: #ced6ed;
}

.submit-btn {
  flex: 1;
  height: 44px;
  background-color: var(--md-sys-color-primary, #1a73e8);
  color: var(--md-sys-color-on-primary, #fff);
  border: none;
  border-radius: var(--shape-corner-full, 9999px);
  cursor: pointer;
  transition: background-color 0.2s ease, box-shadow 0.2s ease;
  font-size: 15px;
  font-weight: 500;
}

.submit-btn:hover {
  background-color: var(--md-sys-color-primary-hover, #1765cc);
  box-shadow: var(--elevation-1, 0 1px 2px rgba(0,0,0,0.3));
}

.submit-btn:disabled {
  background-color: #999;
  cursor: not-allowed;
}
</style>