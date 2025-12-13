import { createRouter, createWebHistory } from 'vue-router';
import Login from '../views/Login.vue';
import Home from '../views/Home.vue';
import ChangePassword from '../views/ChangePassword.vue';
import StandardDetail from '../views/StandardDetail.vue';
import LoginFormView from '../views/LoginFormView.vue';

const routes = [
  { path: '/', redirect: '/loginformview' },
    // 登录表单页（无需权限）
    { path: '/loginformview', component: LoginFormView, meta: { requiresAuth: false } },
    // 登录页（无需权限）

  { path: '/login', component: Login, meta: { requiresAuth: false } },
  // 主页（需登录）
  { 
    path: '/home', 
    component: Home, 
    meta: { requiresAuth: true } 
  },
  // 标准详情页
  {
    path: '/standard/:standard_no',
    component: StandardDetail,
    meta: { requiresAuth: true }
  },
  // 修改密码页（需登录）
  { 
    path: '/change-password', 
    component: ChangePassword, 
    meta: { requiresAuth: true } 
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

function getStoredUserInfo() {
  const raw = localStorage.getItem('userInfo');
  if (!raw) return null;
  try {
    const parsed = JSON.parse(raw);
    if (parsed && typeof parsed === 'object') return parsed;
  } catch (e) {
    // ignore
  }
  // userInfo 存在但不可解析/无效：清理避免白屏
  localStorage.removeItem('userInfo');
  return null;
}

// 路由守卫：未登录用户跳转登录页
router.beforeEach((to, from, next) => {
  const isLoggedIn = !!getStoredUserInfo();
  if (to.meta.requiresAuth && !isLoggedIn) {
    next('/login');
  } else {
    next();
  }
});

export default router;