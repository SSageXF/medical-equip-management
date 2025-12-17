<template>
  <section class="login-section" ref="sectionRef">
    <!-- 添加main-card大卡片 -->
    <div class="main-card">
      <div class="login-container">
        <div class="product-view" v-if="!showLogin">
          <div class="content-wrapper">
            <!-- 修改标题部分，添加英文标题 -->
            <div class="title-container">
              <h1>医疗器械标准内容的信息化数据库</h1>
              <p class="english-title">Informatized Database of Medical Device Standards</p>
            </div>

            
            <div class="features-container">
              <div class="features-grid">
                <div class="feature-card">
                  <div class="feature-icon">
                    <img src="@/pictures/icon1.png" alt="图标" width="50" height="50">
                  </div>
                  <div class="feature-content">
                    <h3>标准库管理</h3>
                    <p>支持Excel批量导入与在线编辑，实现标准内容集中存储与快速检索。</p>
                  </div>
                </div>

                <div class="feature-card">
                  <div class="feature-icon">
                    <img src="@/pictures/icon2.png" alt="图标" width="50" height="50">
                  </div>
                  <div class="feature-content">
                    <h3>智能文档编辑</h3>
                    <p>基于模板自动引用标准库内容，联动生成检验方法并导出规范Word。</p>
                  </div>
                </div>

                <div class="feature-card">
                  <div class="feature-icon">
                    <img src="@/pictures/icon3.png" alt="图标" width="50" height="50">
                  </div>
                  <div class="feature-content">
                    <h3>协作流程处理</h3>
                    <p>多角色权限控制，实现报错提交、处理、反馈的闭环协作流程。</p>
                  </div>
                </div>

                <div class="feature-card">
                  <div class="feature-icon">
                    <img src="@/pictures/icon4.png" alt="图标" width="50" height="50">
                  </div>
                  <div class="feature-content">
                    <h3>自定义报表输出</h3>
                    <p>按角色生成可配置字段的Excel报表，支持灵活导出与本地编辑。</p>
                  </div>
                </div>
              </div>
            </div>
</div>
        </div>
      </div>
    </div>
            <div>
              <div class="action-buttons">
                <button class="primary-btn" @click="goToLogin">
                  <i class="fas fa-sign-in-alt"></i>
                  立即登录
                </button>
              </div>
            </div>
          
  </section>
</template>

<script>
import { ref } from 'vue';
import { useRouter } from 'vue-router';

export default {
  name: 'LoginPageView',
  components: {
    // 移除所有不必要的组件注册
  },
  props: {
    showLogin: {
      type: Boolean,
      default: false // 修改默认值为false，默认显示产品介绍视图
    }
  },
  setup(props) {
    const router = useRouter(); // 使用Vue Router进行页面跳转
    const sectionRef = ref();
    
    // 跳转到登录页面
    const goToLogin = () => {
      router.push('/login'); // 跳转到Login.vue页面
    };

    return {
      sectionRef,
      goToLogin
    };
  }
};
</script>

<style scoped>
/* 使用与Login.vue相同的深灰色背景 */
.login-section {
  position: relative;
  height: 100vh;
  background: linear-gradient(to bottom, #1e1d1dc8, #1a1a1a68);
  display: flex;
  justify-content: center;
  align-items: center;
  font-family: "Segoe UI", "Microsoft YaHei", sans-serif;
  color: #fff;
  overflow: hidden;
  padding: 20px;
}

/* 主矩形卡片 - 与login.vue保持一致 */
.main-card {
  position: relative;
    width: 60%;
    max-width: 1200px;
    min-height: 550px;
    max-height: 700px;
    height: 75vh;
    background: rgba(40, 40, 40, 0.9);
    border-radius: 24px;
    overflow: auto;
    box-shadow: 0 0 35px rgba(0, 0, 0, 0.6);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 30px;
    margin-top: 50px;
}

.login-container {
  position: relative;
  z-index: 2;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.content-wrapper {
  max-width: 1000px;
  width: 100%;
  padding: 20px;
  text-align: center;
}

/* 标题样式 - 参考login.vue的app-description */
.title-container {
  text-align: center;
  margin-bottom: 30px;
  margin-top: 20px; /* 增加上边距，使标题下移 */
}

h1 {
  font-size: 2rem;
  font-weight: bold;
  color: white;
  margin: 0 0 12px 0;
  text-align: center;
  letter-spacing: 0.5px;
  line-height: 1.2;
}

/* 英文标题样式 - 参考login.vue的英文标题样式 */
.english-title {
  font-size: 1.1rem;
  opacity: 0.8;
  letter-spacing: 1px;
  margin: 0;
  color: white;
}

/* 副标题样式 */
.subtitle-container {
  text-align: center;
  margin-bottom: 40px;
}

.subtitle {
  font-size: 1.2rem;
  color: white;
  opacity: 0.7; /* 添加透明度使文字变浅 */
  margin: 0;
}

/* 功能卡片容器 - 调整下边距，使卡片整体下移 */
.features-container {
  margin-bottom: 10px;
  margin-top: 30px;
}

/* 功能网格布局 */
.features-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 30px;
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 40px;
}

/* 功能卡片样式 - 优化布局，图标在左，文字在右 */
.feature-card {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(15px);
  border-radius: 20px;
  padding: 20px 30px;
  border: 1px solid rgba(255, 255, 255, 0.15);
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  min-height: 150px;
   min-width: 350px;
}

.feature-card:hover {
  transform: translateY(-3px);
  background: rgba(255, 255, 255, 0.15);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.25);
  border-color: rgba(255, 255, 255, 0.25);
}

/* 图标样式 - 优化尺寸和位置 */
.feature-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  background: linear-gradient(135deg, #4a4a4a, #666666);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 25px;
  flex-shrink: 0;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.2);
}

.feature-icon img {
  width: 40px;
  height: 40px;
  object-fit: contain;
  filter: brightness(0.9);
}

/* 功能内容样式 - 优化文字大小和居中 */
.feature-content {
  flex: 1;
  text-align: left;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.feature-content h3 {
  font-size: 1.1rem;
  font-weight: 600;
  margin-bottom: 8px;
  color: white;
  line-height: 1.3;
}

.feature-content p {
  color: rgba(255, 255, 255, 0.85);
  font-size: 0.8rem;
  line-height: 1.5;
  margin: 0;
  opacity: 0.9;
}

/* 操作按钮样式 - 参考login.vue的按钮风格 */
.action-buttons {
  display: flex;
  gap: 20px;
  justify-content: center;
  align-items: center;
  margin-bottom: 40px;
  margin-top: 60px;
}

.primary-btn {
  padding: 14px 30px;
  border-radius: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 10px;
  border: none;
  background: linear-gradient(90deg, #03112097, #102d3572);
  color: white;
  box-shadow: 0 4px 25px rgba(0, 0, 0, 0.3);
}

.primary-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.4);
  background: linear-gradient(90deg, #031120c0, #102d35a0);
}

/* 响应式设计 */
@media (max-width: 900px) {
  .main-card {
    width: 95%;
    min-height: auto;
    padding: 20px;
    height: auto;
    max-height: none;
  }

  h1 {
    font-size: 1.8rem;
  }

  .english-title {
    font-size: 1rem;
  }

  .features-grid {
    grid-template-columns: 1fr;
    gap: 16px;
    padding: 0 10px;
  }

  .feature-card {
    padding: 16px;
    min-height: 100px;
  }

  .feature-icon {
    width: 45px;
    height: 45px;
    margin-right: 15px;
  }

  .feature-icon img {
    width: 25px;
    height: 25px;
  }

  .feature-content h3 {
    font-size: 1rem;
  }

  .feature-content p {
    font-size: 0.85rem;
  }

  .action-buttons {
    margin-top: 40px;
    margin-bottom: 30px;
  }

  .primary-btn {
    padding: 12px 24px;
    font-size: 1rem;
  }
}
</style>



<style scoped>
/* 保持原有的样式代码 */
.login-section {
  height: 100vh;
  display: flex;
  flex-direction: column;
  position: relative;
}

.login-background {
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at 20% 80%, rgba(59, 130, 246, 0.1) 0%, transparent 50%),
              radial-gradient(circle at 80% 20%, rgba(30, 58, 138, 0.1) 0%, transparent 50%),
              linear-gradient(135deg, #0f1b3a 0%, #1e3a8a 100%);
}

.login-container {
  position: relative;
  z-index: 2;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
}

/* 添加基本的登录表单样式 */
.login-form {
  background: white;
  padding: 40px;
  border-radius: 10px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
}

.login-form h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #666;
}

.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 5px;
  font-size: 16px;
}

.login-button {
  width: 100%;
  height: 44px;
  padding: 0 24px;
  background: var(--md-sys-color-primary, #1a73e8);
  color: var(--md-sys-color-on-primary, #ffffff);
  border: none;
  border-radius: var(--shape-corner-full, 9999px);
  font-size: 16px;
  cursor: pointer;
  margin-bottom: 10px;
  font-weight: 500;
  transition: background-color 0.2s ease, box-shadow 0.2s ease;
}

.login-button:hover {
  background: var(--md-sys-color-primary-hover, #1765cc);
  box-shadow: var(--elevation-1, 0 1px 2px rgba(0,0,0,0.3));
}

.back-button {
  width: 100%;
  height: 44px;
  padding: 0 24px;
  background: var(--md-sys-color-secondary-container, #dbe2f9);
  color: var(--md-sys-color-on-secondary-container, #0d1d39);
  border: none;
  border-radius: var(--shape-corner-full, 9999px);
  font-size: 16px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.2s ease;
}

.back-button:hover {
  background: #ced6ed;
}
</style>