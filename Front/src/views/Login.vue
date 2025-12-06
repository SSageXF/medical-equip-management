<template>
  <div class="login-page">
    <div class="background"></div>

    <div class="main-card">
      <div class="trapezoid-card">
        <div class="app-description">
          <h2>医疗器械标准内容的信息化数据库</h2>
          <p>Informatized Database of Medical Device Standards</p>
        </div>
      </div>

      <!-- 登录区域 -->
      <div class="form-wrapper">
          <!-- 添加返回首页按钮 -->
                <div class="back-to-home">
                  <button class="back-btn" @click="goToHome">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                      <path d="M19 12H5M12 19l-7-7 7-7" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    </svg>
                    返回首页
                  </button>
                </div>

        <form class="login-form" @submit.prevent="handleLogin">
          <!-- 用户名 -->
          <div class="form-group">
            <label for="user_name" class="form-label">用户名</label>
            <input
              type="text"
              id="user_name"
              v-model="loginForm.user_name"
              class="form-input"
              placeholder="请输入用户名"
              required
            >
          </div>

          <!-- 密码 -->
          <div class="form-group">
            <label for="password" class="form-label">密码</label>
            <input
              type="password"
              id="password"
              v-model="loginForm.password"
              class="form-input"
              placeholder="请输入密码"
              required
            >
          </div>

          <!-- 验证码 -->
          <div class="form-group captcha-group">
            <label for="captcha" class="form-label">验证码</label>
            <div class="captcha-box">
              <input
                type="text"
                id="captcha"
                v-model="loginForm.captchaInput"
                class="form-input captcha-input"
                placeholder="请输入验证码"
                required
              >
              <canvas
                ref="captchaCanvas"
                class="captcha-canvas"
                width="100"
                height="40"
                @click="generateCaptcha"
                title="点击刷新"
              ></canvas>
            </div>
          </div>

          <!-- 错误提示 -->
          <p class="error-text" v-if="errorMsg">{{ errorMsg }}</p>

          <!-- 登录按钮 -->
          <button type="submit" class="login-btn" :disabled="isLoading">
            <span v-if="isLoading">登录中...</span>
            <span v-else>登录</span>
          </button>
        </form>
      </div>
      <div class="logo-one">1</div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { loginApi } from '@/api/auth'; // 引入后端接口模块

const router = useRouter();


const goToHome = () => {
  router.push('/loginformview');
};

// 表单数据
const loginForm = reactive({
  user_name: '',
  password: '',
  captchaInput: ''
});

const isLoading = ref(false);
const errorMsg = ref('');

const captchaText = ref('');
const captchaCanvas = ref(null);

// 生成验证码
const generateCaptcha = () => {
  const ctx = captchaCanvas.value.getContext('2d');
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  captchaText.value = Array.from({ length: 4 }, () =>
    chars.charAt(Math.floor(Math.random() * chars.length))
  ).join('');

  ctx.clearRect(0, 0, 100, 40);
  ctx.fillStyle = '#f2f5f9';
  ctx.fillRect(0, 0, 100, 40);

  ctx.font = '22px bold Arial';
  ctx.fillStyle = '#1e293b';
  ctx.textBaseline = 'middle';
  ctx.textAlign = 'center';
  ctx.fillText(captchaText.value, 50, 20);

  for (let i = 0; i < 3; i++) {
    ctx.strokeStyle = `rgba(0,0,0,${Math.random() * 0.3})`;
    ctx.beginPath();
    ctx.moveTo(Math.random() * 100, Math.random() * 40);
    ctx.lineTo(Math.random() * 100, Math.random() * 40);
    ctx.stroke();
  }
};

onMounted(() => generateCaptcha());

// 登录函数
const handleLogin = async () => {
  try {
    isLoading.value = true;
    errorMsg.value = '';

    // 验证码验证逻辑（保持不变）
    if (loginForm.captchaInput.toUpperCase() !== captchaText.value.toUpperCase()) {
      errorMsg.value = '验证码错误';
      generateCaptcha();
      isLoading.value = false;
      return;
    }

    // ✅ 使用真实后端接口
    const response = await loginApi(loginForm);

    // ✅ 暂时保留模拟后端逻辑（当你没连后端时）
    //await new Promise(resolve => setTimeout(resolve, 1000));

    /*let mockResponse;
    if (loginForm.user_name === 'admin' && loginForm.password === '123456') {
      mockResponse = {
        code: 200,
        message: '登录成功',
        data: { user_name: 'admin', role: 1 }
      };
    } else if (loginForm.user_name !== 'admin') {
      mockResponse = { code: 401, message: '用户名不存在' };
    } else {
      mockResponse = { code: 401, message: '密码错误' };
    }*/

    // ✅ 结果处理逻辑保持一致
    //const response = mockResponse; // 或者使用真实的 response

    if (response.code === 200) {
      localStorage.setItem('userInfo', JSON.stringify(response.data));
      router.push('/home');
    } else {
      errorMsg.value = response.message;
      generateCaptcha();
    }

  } catch (error) {
    errorMsg.value = '网络错误，请稍后重试';
    generateCaptcha();
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped src="../styles/Login.css"></style>
