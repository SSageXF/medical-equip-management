<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <header class="home-header">
      <h2>医疗器械标准信息化数据库平台</h2>
      <div class="user-info">
        <span class="user-role">
          角色：{{ userInfo.role === 1 ? '管理员' : userInfo.role === 2 ? '数据输入人员' : (userInfo.role === 3 ? '业务人员' : userInfo.role === 4 ? '质量人员' : userInfo.role === 5 ? '设备人员' : userInfo.role === 6 ? '实验室人员' : '未知') }}
        </span>
        <button class="logout-btn" @click="handleLogout">退出登录</button>
      </div>
    </header>

    <!-- 主体内容：左侧导航 + 右侧数据区域 -->
    <div class="home-main" :class="{ 'aside-collapsed': sidebarCollapsed }">
      <!-- 左侧导航栏 -->
      <aside class="home-aside">
        <div class="aside-header">
          <div class="logo-area">
            <div class="logo-icon">
              <svg width="32" height="32" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M19 3H5C3.89543 3 3 3.89543 3 5V19C3 20.1046 3.89543 21 5 21H19C20.1046 21 21 20.1046 21 19V5C21 3.89543 20.1046 3 19 3Z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M12 8V16" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                <path d="M8 12H16" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </div>
            <span class="logo-text">医疗标准数据库</span>
          </div>
        </div>
        <div class="sidebar-toggle-wrapper">
          <button class="sidebar-toggle" @click="toggleSidebar" :aria-expanded="!sidebarCollapsed" :aria-label="sidebarCollapsed ? '展开侧栏' : '收起侧栏'">
            <span class="toggle-icon" aria-hidden="true">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <line x1="3" y1="6" x2="21" y2="6" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                <line x1="3" y1="12" x2="21" y2="12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                <line x1="3" y1="18" x2="21" y2="18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
              </svg>
            </span>
            <span class="toggle-label">{{ sidebarCollapsed ? '展开侧栏' : '收起侧栏' }}</span>
          </button>
        </div>
        <nav>
          <ul>
            <li class="nav-item" :class="{ active: currentView === 'home' }" @click="currentView = 'home'">
              <span class="nav-icon" aria-hidden>
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M3 11.5L12 4l9 7.5" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/><path d="M5 21V12h14v9" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>
              </span>
              <span class="nav-label">首页</span>
            </li>
            <li v-if="userInfo.role !== 1" class="nav-item" :class="{ active: currentView === 'standard' }" @click="currentView = 'standard'">
              <span class="nav-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><rect x="3" y="4" width="18" height="16" rx="2" stroke="currentColor" stroke-width="1.6"/><path d="M7 8h10" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/></svg>
              </span>
              <span class="nav-label">标准数据库</span>
            </li>
            <!-- <li class="nav-item" :class="{ active: currentView === 'product' }" @click="currentView = 'product'">
              <span class="nav-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M3 7h18v10H3z" stroke="currentColor" stroke-width="1.6"/><path d="M7 3v4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/></svg>
              </span>
              <span class="nav-label">产品技术要求</span>
            </li> -->
            <li v-if="userInfo.role !== 1" class="nav-item" :class="{ active: currentView === 'wordExport' }" @click="currentView = 'wordExport'">
                            <span class="nav-icon">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/><path d="M14 2v6h6" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/><path d="M16 13H8" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/><path d="M16 17H8" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/><path d="M10 9H8" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/></svg>
                           </span>
                            <span class="nav-label">产品技术要求</span>
            </li>
            <li class="nav-item" :class="{ active: currentView === 'report' }" @click="currentView = 'report'">
              <span class="nav-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M3 3h18v18H3z" stroke="currentColor" stroke-width="1.6"/><path d="M7 12h10" stroke="currentColor" stroke-width="1.6"/></svg>
              </span>
              <span class="nav-label">报表中心</span>
            </li>

            <li class="nav-item" :class="{ active: currentView === 'changePassword' }" @click="currentView = 'changePassword'">
              <span class="nav-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><rect x="3" y="11" width="18" height="10" rx="2" stroke="currentColor" stroke-width="1.6"/><path d="M7 11V7a5 5 0 0 1 10 0v4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>
              </span>
              <span class="nav-label">个人中心</span>
            </li>
            <li v-if="userInfo.role === 2" class="nav-item" :class="{ active: currentView === 'error' }" @click="openErrorManagement">
              <span class="nav-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/></svg>
              </span>
              <span class="nav-label">报错处理</span>
            </li>
            <li v-if="userInfo.role === 1" class="nav-item" :class="{ active: currentView === 'system' }" @click="currentView = 'system'">
              <span class="nav-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 2v4" stroke="currentColor" stroke-width="1.6"/><path d="M5 7l14 0" stroke="currentColor" stroke-width="1.6"/><path d="M7 11h10v8H7z" stroke="currentColor" stroke-width="1.6"/></svg>
              </span>
              <span class="nav-label">系统管理</span>
            </li>

             

          </ul>
        </nav>
      </aside>

      <!-- 右侧内容区 -->
      <main class="home-content">

          <div v-if="currentView === 'wordExport'" class="content-word-export">
            <!-- 导入的WordExport组件 -->

            <MedicalTechRequirementEditor />

            <WordExport />

          </div>
        <!-- 标准数据库区域 -->
        <div v-if="currentView === 'standard' && userInfo.role !== 1" class="content-standard">
          <h2 class="page-title">标准数据库管理</h2>

          <div class="search-bar">
            <input
              type="text"
              v-model="standardSearchKeyword"
              class="search-input"
              placeholder="输入标准编号(必须含年代号或关键词搜索...)"
              @keyup.enter="handleStandardSearch"
            >
            <button class="btn primary search-btn" @click="handleStandardSearch" :disabled="standardSearchLoading">
              <span v-if="standardSearchLoading">搜索中...</span>
              <span v-else>搜索</span>
            </button>
            <button v-if="userInfo.role === 2" class="btn primary new-standard" @click="openNewStandard">新增标准</button>
          </div>
          <!-- 新增：使用设备模态框（修改为左右分栏布局） -->
                    <div v-if="equipmentModalVisible" class="modal-overlay">
                      <div class="modal-window modal-split-layout">
                        <div class="modal-header">
                          <h3>更改使用设备 - {{ currentEquipmentRecord?.standard_no || '设备信息' }}</h3>
                          <button class="close-btn" @click="closeEquipmentModal">
                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none"><path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
                          </button>
                        </div>
                        <div class="modal-body split-body">
                          <!-- Left: Excel Preview -->
                          <div class="preview-pane">
                            <div v-if="equipmentLoading" class="loading-container">
                              <svg class="spin" width="32" height="32" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="#0b57d0" stroke-width="3" stroke-dasharray="31.4 31.4" stroke-linecap="round"/></svg>
                              <span>正在加载标准文件...</span>
                            </div>
                            <div v-else style="flex: 1; position: relative; width: 100%; height: 100%;">
                              <div id="luckysheet-equipment-preview" style="margin:0px;padding:0px;position:absolute;width:100%;height:100%;left: 0px;top: 0px;"></div>
                            </div>
                          </div>
                          
                          <!-- Right: Equipment Form -->
                          <div class="form-pane">
                            <div class="form-header">
                              <h4>填写设备使用信息</h4>
                              <p class="form-desc">请对照左侧标准文件，填写设备使用相关信息。</p>
                            </div>
                            
                            <div class="form-group">
                              <label class="form-label">文件ID</label>
                              <input v-model="equipmentForm.fileId" class="form-input" readonly disabled />
                            </div>
          
                            <div class="form-group">
                              <label class="form-label">检验项目编号</label>
                              <input v-model="equipmentForm.projectNo" class="form-input" placeholder="请输入检验项目编号" />
                            </div>
                            
                            <div class="form-group" style="flex: 1; display: flex; flex-direction: column;">
                              <label class="form-label">使用设备描述</label>
                              <textarea 
                                v-model="equipmentForm.useEquipment" 
                                class="form-input" 
                                style="flex: 1; resize: none; padding: 12px; line-height: 1.5;" 
                                placeholder="请详细描述使用的设备，如：电子血压计、血糖仪、心电图机等..."
                              ></textarea>
                            </div>
                            
                            <div class="form-actions">
                              <button class="btn" @click="closeEquipmentModal">取消</button>
                              <button class="btn theme-submit" @click="saveEquipmentUsage" :disabled="isSavingEquipment">
                                <span v-if="isSavingEquipment">保存中...</span>
                                <span v-else>保存</span>
                              </button>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
            <!-- 新增/修改标准模态 -->
            <div v-if="standardModalVisible" class="modal-overlay">
              <div class="modal-window" :class="isEditingStandard ? 'modal-fullscreen' : 'modal-medium'">
                <div class="modal-header">
                  <div style="display:flex;align-items:center;gap:12px;">
                    <h3>{{ isEditingStandard ? '修改标准 - 在线编辑' : '新增标准' }}</h3>
                    <!-- 编辑模式下，保存按钮移到顶部 -->
                    <div v-if="isEditingStandard" style="display:flex;gap:8px;">
                      <button class="btn theme-submit header-primary-btn" @click="submitStandard" style="padding: 4px 12px; font-size: 13px;">保存修改</button>
                      <button class="btn header-primary-btn" @click="standardModalVisible = false" style="padding: 4px 12px; font-size: 13px;">取消</button>
                    </div>
                  </div>
                  <button class="close-btn" @click="standardModalVisible = false">X</button>
                </div>
                <div class="modal-body" :style="isEditingStandard ? { padding: 0, flex: 1, display: 'flex', flexDirection: 'column', overflow: 'hidden', maxHeight: 'none' } : {}">
                  <!-- 如果是新增模式，显示文件上传 -->
                  <div v-if="!isEditingStandard" class="upload-container">
                    <div 
                      class="upload-area" 
                      @click="triggerFileInput"
                      @dragover.prevent
                      @drop.prevent="handleDrop"
                    >
                      <input 
                        type="file" 
                        ref="fileInput" 
                        accept=".xlsx, .xls" 
                        class="hidden-input" 
                        @change="handleFileChange"
                      />
                      <div class="upload-icon">
                        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                          <path d="M12 16V8" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                          <path d="M9 11L12 8L15 11" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                          <path d="M8 16H16" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                          <path d="M3 12C3 7.02944 7.02944 3 12 3C16.9706 3 21 7.02944 21 12C21 16.9706 16.9706 21 12 21C7.02944 21 3 16.9706 3 12Z" stroke="currentColor" stroke-width="1.5"/>
                        </svg>
                      </div>
                      <div v-if="!selectedFile" class="upload-text">点击或拖拽上传 Excel 文件</div>
                      <div v-else class="upload-text file-name">{{ selectedFile.name }}</div>
                      <div class="upload-hint">支持 .xlsx, .xls 格式</div>
                    </div>
                  </div>
                  
                  <!-- 如果是编辑模式，显示 Luckysheet -->
                  <div v-else style="flex: 1; position: relative; width: 100%; height: 100%;">
                    <div id="luckysheet" style="margin:0px;padding:0px;position:absolute;width:100%;height:100%;left: 0px;top: 0px;"></div>
                  </div>
                </div>
                <!-- 编辑模式下隐藏底部 Footer -->
                <div class="modal-footer" :class="isEditingStandard ? 'modal-footer-right' : 'add-modal-footer'" v-if="!isEditingStandard">
                  <button class="btn" @click="standardModalVisible = false">取消</button>
                  <button class="btn theme-submit" @click="submitStandard">保存</button>
                </div>
              </div>
            </div>

          <!-- 详情模态（Excel 预览风格） -->
          <div v-if="detailModalVisible" class="modal-overlay">
            <div class="modal-window modal-excel">
              <div class="modal-header">
                <h3>标准详情 - {{ detailData?.standard_no || '预览' }}</h3>
                <button class="close-btn" @click="closeDetailModal">X</button>
              </div>
              <div class="modal-body" style="padding: 0; flex: 1; display: flex; flex-direction: column; max-height: none;">
                <div v-if="detailLoading" style="padding: 20px;">加载中...</div>
                <div v-else style="flex: 1; height: 100%; position: relative;">
                  <div id="luckysheet-preview" style="margin:0px;padding:0px;position:absolute;width:100%;height:100%;left:0;top:0;"></div>
                </div>
              </div>
            </div>
          </div>
          <GetStandardNoList
            ref="standardNoListRef"
            :user-info="userInfo"
            @view-detail="handleViewDetail"
            @edit="handleEdit"
            @equipment="openEquipmentModal"
            @delete="doDeleteStandard"
            @report="openSendModal"
          />
        </div>
                        <!-- 其他功能区域（首页/修改密码等） -->
                        <div v-if="currentView === 'home'" class="content-home">
                          <div class="home-white-container">
                            <!-- 欢迎区域 -->
                            <div class="welcome-section">
                              <h2 class="welcome-title">欢迎回来，{{ userInfo.user_name }}！</h2>
                              <p class="welcome-subtitle">您可通过左侧导航使用标准库检索、详情查看等功能，或进入个人中心修改密码。</p>
                            </div>
                            
                            <!-- 功能卡片网格 -->
                            <div class="features-grid">
                              <div v-if="userInfo.role !== 1" class="feature-card" @click="currentView = 'standard'">
                                <div class="feature-icon">
                                  <svg width="50" height="50" viewBox="0 0 24 24" fill="none">
                                    <path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-1 16H6c-.55 0-1-.45-1-1V6c0-.55.45-1 1-1h12c.55 0 1 .45 1 1v12c0 .55-.45 1-1 1zm-4.44-6.19l-2.35 3.02-1.56-1.88c-.2-.25-.58-.24-.78.01l-1.74 2.23c-.26.33-.02.81.39.81h8.98c.41 0 .65-.47.4-.8l-2.55-3.39c-.19-.26-.59-.26-.79 0z" fill="#0b57d0"/>
                                  </svg>
                                </div>
                                <div class="feature-content">
                                  <h3>标准库检索</h3>
                                </div>
                              </div>
                              
                                 <div v-if="userInfo.role !== 1" class="feature-card" @click="currentView = 'wordExport'">
                                              <div class="feature-icon">
                                                 <svg width="50" height="50" viewBox="0 0 24 24" fill="none">
                                                <path d="M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z" fill="#0b57d0"/>
                                                   </svg>
                                                 </div>
                                                    <div class="feature-content">
                                                     <h3>产品技术要求</h3>
                                                  </div>
                                    </div>
                              
                              <div class="feature-card" @click="currentView = 'report'">
                                <div class="feature-icon">
                                  <svg width="50" height="50" viewBox="0 0 24 24" fill="none">
                                    <path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-1 16H6c-.55 0-1-.45-1-1V6c0-.55.45-1 1-1h12c.55 0 1 .45 1 1v12c0 .55-.45 1-1 1zm-3-7h-2v-2h2v2zm-4 0H8v-2h4v2zm-4 4h8v-2H8v2z" fill="#0b57d0"/>
                                  </svg>
                                </div>
                                <div class="feature-content">
                                  <h3>报表中心</h3>
                                </div>
                              </div>
                              
                              <div class="feature-card" @click="currentView = 'changePassword'">
                                <div class="feature-icon">
                                  <svg width="50" height="50" viewBox="0 0 24 24" fill="none">
                                    <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z" fill="#0b57d0"/>
                                  </svg>
                                </div>
                                <div class="feature-content">
                                  <h3>个人中心</h3>
                                </div>
                              </div>
                              
                             <!-- 管理员页面：显示管理中心；普通用户：显示报错处理 -->
                                                           <div v-if="userInfo.role === 1" class="feature-card" @click="currentView = 'system'">
                                                             <div class="feature-icon">
                                                               <svg width="50" height="50" viewBox="0 0 24 24" fill="none">
                                                                 <path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM7 7h10v2H7V7zm0 4h10v2H7v-2zm0 4h7v2H7v-2z" fill="#0b57d0"/>
                                                               </svg>
                                                             </div>
                                                             <div class="feature-content">
                                                               <h3>系统管理</h3>
                                                             </div>
                                                           </div>
                                                           <div v-else class="feature-card" @click="currentView = 'error'">
                                                             <div class="feature-icon">
                                                               <svg width="50" height="50" viewBox="0 0 24 24" fill="none">
                                                                 <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z" fill="#0b57d0"/>
                                                               </svg>
                                                             </div>
                                                             <div class="feature-content">
                                                               <h3>报错处理</h3>
                                                             </div>
                                                           </div>
                              
                           
                            </div>
                          </div>
                        </div>

        <div v-if="currentView === 'changePassword'" class="content-change-password">
          <div class="change-password-card">
            <!-- 顶部图标和标题 -->
            <div class="card-header">
              <div class="header-icon">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <rect x="3" y="11" width="18" height="10" rx="2" stroke="currentColor" stroke-width="1.5"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                  <circle cx="12" cy="16" r="1.5" fill="currentColor"/>
                </svg>
              </div>
              <h2 class="card-title">修改密码</h2>
            </div>
            
            <form class="password-form" @submit.prevent="handleUpdatePassword">
              <!-- 旧密码 -->
              <div class="form-group">
                <label for="oldPassword" class="form-label">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M12 2C9.24 2 7 4.24 7 7v4H5c-1.1 0-2 .9-2 2v9c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2v-9c0-1.1-.9-2-2-2h-2V7c0-2.76-2.24-5-5-5zm0 2c1.66 0 3 1.34 3 3v4H9V7c0-1.66 1.34-3 3-3z" fill="currentColor" opacity="0.6"/></svg>
                  旧密码
                </label>
                <div class="input-wrapper">
                  <input
                    :type="showOldPwd ? 'text' : 'password'"
                    id="oldPassword"
                    v-model="passwordForm.Old_password"
                    class="form-input"
                    placeholder="请输入当前密码"
                    required
                  >
                  <button type="button" class="toggle-pwd" @click="showOldPwd = !showOldPwd">
                    <svg v-if="!showOldPwd" width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z" fill="currentColor"/></svg>
                    <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z" fill="currentColor"/></svg>
                  </button>
                </div>
              </div>
              
              <!-- 新密码 -->
              <div class="form-group">
                <label for="newPassword" class="form-label">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zM9 6c0-1.66 1.34-3 3-3s3 1.34 3 3v2H9V6zm9 14H6V10h12v10zm-6-3c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2z" fill="currentColor" opacity="0.6"/></svg>
                  新密码
                </label>
                <div class="input-wrapper">
                  <input
                    :type="showNewPwd ? 'text' : 'password'"
                    id="newPassword"
                    v-model="passwordForm.New_password"
                    class="form-input"
                    placeholder="请输入新密码（至少6位）"
                    required
                    minlength="6"
                  >
                  <button type="button" class="toggle-pwd" @click="showNewPwd = !showNewPwd">
                    <svg v-if="!showNewPwd" width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z" fill="currentColor"/></svg>
                    <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z" fill="currentColor"/></svg>
                  </button>
                </div>
                <!-- 密码强度指示器 -->
                <div class="password-strength" v-if="passwordForm.New_password">
                  <div class="strength-bar">
                    <div class="strength-fill" :class="passwordStrength.level" :style="{ width: passwordStrength.percent + '%' }"></div>
                  </div>
                  <span class="strength-text" :class="passwordStrength.level">{{ passwordStrength.text }}</span>
                </div>
              </div>
              
              <!-- 确认新密码 -->
              <div class="form-group">
                <label for="confirmPassword" class="form-label">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none"><path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41L9 16.17z" fill="currentColor" opacity="0.6"/></svg>
                  确认新密码
                </label>
                <div class="input-wrapper">
                  <input
                    :type="showConfirmPwd ? 'text' : 'password'"
                    id="confirmPassword"
                    v-model="confirmPassword"
                    class="form-input"
                    :class="{ 'input-error': confirmError, 'input-success': confirmPassword && !confirmError }"
                    placeholder="请再次输入新密码"
                    required
                    minlength="6"
                  >
                  <button type="button" class="toggle-pwd" @click="showConfirmPwd = !showConfirmPwd">
                    <svg v-if="!showConfirmPwd" width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z" fill="currentColor"/></svg>
                    <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z" fill="currentColor"/></svg>
                  </button>
                  <svg v-if="confirmPassword && !confirmError" class="check-icon" width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41L9 16.17z" fill="#146c2e"/></svg>
                </div>
                <p class="error-text" v-if="confirmError">{{ confirmError }}</p>
              </div>
              
              <!-- 提示信息 -->
              <div class="tips-box">
                <div class="tip-item">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z" fill="currentColor"/></svg>
                  <span>密码长度至少6位</span>
                </div>
                <div class="tip-item">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z" fill="currentColor"/></svg>
                  <span>建议使用字母、数字和符号的组合</span>
                </div>
              </div>
              
              <!-- 全局提示 -->
              <div class="message-box error" v-if="errorMsg">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z" fill="currentColor"/></svg>
                <span>{{ errorMsg }}</span>
              </div>
              <div class="message-box success" v-if="successMsg">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z" fill="currentColor"/></svg>
                <span>{{ successMsg }}</span>
              </div>
              
              <!-- 按钮区 -->
              <div class="btn-group">
                <button type="submit" class="submit-btn" :disabled="isLoading || !passwordForm.Old_password || !passwordForm.New_password || !confirmPassword">
                  <svg v-if="isLoading" class="spin" width="20" height="20" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="31.4 31.4" stroke-linecap="round"/></svg>
                  <span v-if="isLoading">提交中...</span>
                  <span v-else>确认修改</span>
                </button>
              </div>
            </form>
          </div>
        </div>
        <div v-if="currentView === 'product'" class="content-product">产品技术要求（待实现）</div>
        <div v-if="currentView === 'report'" class="content-report">
          <ReportCenter />
        </div>
        
        <!-- 报错处理页面（数据输入员专用，全屏展示） -->
        <div v-if="currentView === 'error'" class="content-error">
          <h2 class="page-title">报错信息处理</h2>
          <div class="result-table-container">
            <div v-if="errorList.length === 0" class="no-result" style="padding: 40px; text-align: center; color: #666;">
              暂无待处理的报错信息
            </div>
            <table v-else class="result-table">
              <thead>
                <tr><th>标准编号</th><th>问题描述</th><th>状态</th><th>操作</th></tr>
              </thead>
              <tbody>
                <tr v-for="m in errorList" :key="m.error_id ?? m.id">
                  <td>{{ m.standard_no }}</td>
                  <td>
                    <button class="btn view-btn" @click="openErrorDesc(m)">查看描述</button>
                  </td>
                  <td>
                    <span
                      class="status-badge"
                      :class="getErrorStatus(m) === 1 ? 'published' : 'pending'"
                    >{{ getErrorStatus(m) === 1 ? '已处理' : '未处理' }}</span>
                  </td>
                  <td>
                    <div style="display:flex; gap:8px;">
                      <button v-if="getErrorStatus(m) !== 1" class="btn primary" @click="confirmModifyError(m)">确认修改</button>
                      <button class="btn danger" @click="confirmDeleteError(m)">删除</button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <div v-if="currentView === 'system'" class="content-system">
          <h2 class="page-title">系统管理 - 账户管理</h2>
          <div class="admin-toolbar" style="display:flex;align-items:center;gap:12px;">
            <input v-model="adminSearch" placeholder="请输入用户名搜索" class="search-input" />
            <div style="flex:1"></div>
            <button class="btn view-all-btn" @click="() => { adminSearch=''; loadUsers(); }">查看所有账号</button>
            <button class="btn primary" @click="openAddModal">新增账号</button>
          </div>

          <div class="admin-table">
            <table class="result-table">
              <thead>
                <tr><th>用户名</th><th>用户ID</th><th>角色</th><th>操作</th></tr>
              </thead>
              <tbody>
                <tr v-if="usersLoading"><td colspan="4">加载中...</td></tr>
                <tr v-for="u in filteredUsers" :key="u.user_id">
                  <td>{{ u.user_name }}</td>
                  <td>{{ u.user_id }}</td>
                  <td>{{ roleLabel(u.role) }}</td>
                  <td>
                    <button class="btn view-btn" @click="openViewUser(u)">查看</button>
                    <button class="btn change-btn" @click="openChangePwd(u)">修改密码</button>
                    <button class="btn danger" @click="doDeleteUser(u)">删除</button>
                  </td>
                </tr>
                <tr v-if="!usersLoading && filteredUsers.length === 0"><td colspan="4">暂无账户</td></tr>
              </tbody>
            </table>
          </div>

          <!-- 新增账号模态 -->
          <div v-if="addModalVisible" class="modal-overlay">
            <div class="modal-window modal-medium add-user-modal">
              <div class="modal-header">
                <h3>添加用户</h3>
                <button class="close-btn" @click="addModalVisible = false">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none"><path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
                </button>
              </div>
              <div class="modal-body">
                <div class="form-group">
                  <label class="form-label">用户ID</label>
                  <input v-model="addForm.user_id" class="form-input" placeholder="请输入用户ID" />
                </div>
                <div class="form-group">
                  <label class="form-label">用户名</label>
                  <input v-model="addForm.user_name" class="form-input" placeholder="请输入用户名" />
                </div>
                <div class="form-group">
                  <label class="form-label">角色</label>
                  <select v-model="addForm.role" class="form-input">
                    <option value="">请选择角色</option>
                    <option v-for="r in addRoleOptions" :key="r.value" :value="r.value">{{ r.label }}</option>
                  </select>
                </div>
                <div class="form-group">
                  <label class="form-label">初始密码</label>
                  <input type="password" v-model="addForm.password" class="form-input" placeholder="请设置初始密码" />
                </div>
              </div>
              <div class="modal-footer modal-footer-centered">
                <button class="btn theme-submit" @click="submitAdd">保存用户</button>
              </div>
            </div>
          </div>

          <!-- 修改密码模态 -->
          <div v-if="pwdModalVisible" class="modal-overlay">
            <div class="modal-window modal-medium add-user-modal">
              <div class="modal-header">
                <h3>修改密码</h3>
                <button class="close-btn" @click="pwdModalVisible = false">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none"><path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
                </button>
              </div>
              <div class="modal-body">
                <div class="form-group">
                  <label class="form-label">新密码</label>
                  <input type="password" v-model="pwdForm.new_password" class="form-input" placeholder="请输入新密码" />
                </div>
              </div>
              <div class="modal-footer modal-footer-centered">
                <button class="btn theme-submit" @click="submitChangePwd">提交</button>
              </div>
            </div>
          </div>

          <!-- 查看用户模态 -->
          <div v-if="viewModalVisible" class="modal-overlay">
            <div class="modal-window modal-medium add-user-modal">
              <div class="modal-header">
                <h3>用户信息</h3>
                <button class="close-btn" @click="closeViewUser">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none"><path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
                </button>
              </div>
              <div class="modal-body">
                <div v-if="!viewUser">无用户信息</div>
                <div v-else>
                  <div class="form-group">
                    <label class="form-label">用户名</label>
                    <input class="form-input" :value="viewUser.user_name" disabled readonly />
                  </div>
                  <div class="form-group">
                    <label class="form-label">用户ID</label>
                    <input class="form-input" :value="viewUser.user_id" disabled readonly />
                  </div>
                  <div class="form-group">
                    <label class="form-label">角色</label>
                    <input class="form-input" :value="roleLabel(viewUser.role)" disabled readonly />
                  </div>
                </div>
              </div>
              <div class="modal-footer">
                <!-- No buttons for view mode -->
              </div>
            </div>
          </div>
        </div>
      </main>

      <div v-if="sendModalVisible" class="modal-overlay">
        <div class="modal-window modal-split-layout">
          <div class="modal-header">
            <h3>提交标准报错 - {{ sendForm.standard_no }}</h3>
            <button class="close-btn" @click="sendModalVisible=false">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none"><path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
            </button>
          </div>
          <div class="modal-body split-body">
            <!-- Left: Excel Preview -->
            <div class="preview-pane">
              <div v-if="sendLoading" class="loading-container">
                <svg class="spin" width="32" height="32" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="#0b57d0" stroke-width="3" stroke-dasharray="31.4 31.4" stroke-linecap="round"/></svg>
                <span>正在加载标准文件...</span>
              </div>
              <div v-else style="flex: 1; position: relative; width: 100%; height: 100%;">
                <div id="luckysheet-send-preview" style="margin:0px;padding:0px;position:absolute;width:100%;height:100%;left: 0px;top: 0px;"></div>
              </div>
            </div>
            
            <!-- Right: Form -->
            <div class="form-pane">
              <div class="form-header">
                <h4>填写报错信息</h4>
                <p class="form-desc">请对照左侧标准文件，详细描述您发现的错误内容。</p>
              </div>
              
              <div class="form-group">
                <label class="form-label">标准编号</label>
                <input v-model="sendForm.standard_no" class="form-input" readonly disabled />
              </div>

              <div class="form-group">
                <label class="form-label">标准名称</label>
                <input v-model="sendForm.standard_name" class="form-input" readonly disabled />
              </div>
              
              <div class="form-group" style="flex: 1; display: flex; flex-direction: column;">
                <label class="form-label">问题描述</label>
                <textarea 
                  v-model="sendForm.error_info" 
                  class="form-input" 
                  style="flex: 1; resize: none; padding: 12px; line-height: 1.5;" 
                  placeholder="请详细描述错误位置及正确内容..."
                ></textarea>
              </div>
              
              <div class="form-actions">
                <button class="btn" @click="sendModalVisible=false">取消</button>
                <button class="btn theme-submit" @click="confirmSendError">提交报错</button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 查看报错描述模态 -->
      <div v-if="viewErrorDescVisible" class="modal-overlay">
        <div class="modal-window modal-medium add-user-modal">
          <div class="modal-header">
            <h3>报错描述详情</h3>
            <button class="close-btn" @click="viewErrorDescVisible=false">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none"><path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
            </button>
          </div>
          <div class="modal-body">
            <div class="form-group">
              <label class="form-label">标准编号</label>
              <input :value="currentErrorDesc.standard_no" class="form-input" disabled readonly />
            </div>
            <div class="form-group">
              <label class="form-label">问题描述</label>
              <textarea :value="currentErrorDesc.error_info" rows="6" class="form-input" disabled readonly style="resize: none;"></textarea>
            </div>
          </div>
          <div class="modal-footer">
          </div>
        </div>
      </div>

      <!-- 通用确认模态 -->
      <div v-if="confirmModalVisible" class="modal-overlay">
        <div class="modal-window modal-confirm">
          <div class="modal-header no-border">
            <h3>删除确认</h3>
            <button class="close-btn" @click="confirmModalVisible = false">
              <svg width="14" height="14" viewBox="0 0 14 14" fill="none"><path d="M1 1L13 13M1 13L13 1" stroke="#909399" stroke-width="1.5" stroke-linecap="round"/></svg>
            </button>
          </div>
          <div class="modal-body confirm-body">
            <div class="warning-icon">!</div>
            <p class="confirm-text">删除后数据无法恢复，您确定删除吗？</p>
          </div>
          <div class="modal-footer modal-footer-right no-border">
            <button class="btn btn-cancel" @click="confirmModalVisible = false">取消</button>
            <button class="btn btn-confirm" @click="handleConfirmAction">确定</button>
          </div>
        </div>
      </div>

      <!-- 成功提示 Toast -->
      <div v-if="showSuccessToast" class="success-toast">
        <div class="success-icon">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"></polyline></svg>
        </div>
        <span>{{ successToastMsg }}</span>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import LuckyExcel from 'luckyexcel';
import '../styles/home.css'; // Import styles here
import { updatePasswordApi } from '@/api/auth';
import { changeStandard, getErrorMessages, sendErrorMessage, submitError, deleteError, exportExcel, uploadExcel, deleteFile, searchStandards } from '@/api/standard';
import { transformLuckyToExcel } from '@/utils/excelHelper';
import { checkCount, addCount, deleteCount, changePassword, getRoles } from '@/api/admin';
import ReportCenter from './ReportCenter.vue'; 
import { addEquipmentUsage } from '@/api/equipment'
import WordExport from '../components/WordExport.vue';
import GetStandardNoList from '../components/GetStandardNoList.vue'
import { ElMessage } from 'element-plus';

import MedicalTechRequirementEditor from '../components/MedicalTechRequirementEditor.vue';

const standardNoListRef = ref(null);
const refreshStandardList = async () => {
  try {
    // 使用refresh方法确保清除缓存并重新获取所有fileId和信息
    if (standardNoListRef.value?.refresh) {
      await standardNoListRef.value.refresh(standardSearchKeyword.value);
    } else {
      // 兼容旧版本，传递clearCache选项
      await standardNoListRef.value?.fetchStandardNoList?.(standardSearchKeyword.value, { clearCache: true });
    }
  } catch (e) {
    // ignore
  }
};

const standardSearchKeyword = ref('');
const standardSearchLoading = ref(false);
const handleStandardSearch = async () => {
  standardSearchLoading.value = true;
  try {
    // 搜索时强制刷新，避免后端重新上传导致 fileId 变化但前端仍使用旧值
    if (standardNoListRef.value?.refresh) {
      await standardNoListRef.value.refresh(standardSearchKeyword.value)
    } else {
      await standardNoListRef.value?.fetchStandardNoList?.(standardSearchKeyword.value, { clearCache: true })
      await standardNoListRef.value?.hydrateCurrentPageDetails?.()
    }
  } finally {
    standardSearchLoading.value = false;
  }
};

const resolveLatestStandard = async (item) => {
  const standardNo = item?.standard_no ?? item?.standardNo
  if (!standardNo) return item
  try {
    const res = await searchStandards(standardNo)
    if (res?.code === 200 && res?.data) {
      const data = res.data
      const fileId = data?.fileId ?? data?.id
      return { ...item, ...data, fileId: fileId ?? item?.fileId ?? item?.id }
    }
  } catch (e) {
    // ignore
  }
  return item
}
// 添加设备使用相关状态
const equipmentModalVisible = ref(false)
const currentEquipmentRecord = ref(null)
const isSavingEquipment = ref(false) // 新增：控制保存按钮的禁用状态
const equipmentLoading = ref(false) // 新增：Excel加载状态

const equipmentForm = reactive({ 
  fileId: null, 
  projectNo: '', 
  useEquipment: '' 
})

// 打开设备使用模态框（修改为异步函数）
const openEquipmentModal = async (record) => {
  // 权限控制：更改设备仅设备人员可操作
  if (userInfo.value?.role !== 5) {
    ElMessage.error('仅设备人员可更改使用设备')
    return
  }
  currentEquipmentRecord.value =record
  // 自动读取fileId：优先使用fileId字段，如果没有则使用id字段
  equipmentForm.fileId = record.fileId ?? record.id ?? null
  equipmentForm.projectNo = record.projectNo || ''
  equipmentForm.useEquipment = record.useEquipment || ''
  equipmentModalVisible.value = true
  
  // 加载Excel预览
  await loadEquipmentExcelPreview()
}
// 加载设备使用模态框的Excel预览
const loadEquipmentExcelPreview = async () => {
  if (!equipmentForm.fileId) {
    console.warn('无法获取文件ID，跳过Excel预览加载')
    equipmentLoading.value = false
    return
  }
  
  equipmentLoading.value = true
  try {
    console.log('加载设备使用预览，fileId:', equipmentForm.fileId)
    const blob = await exportExcel(equipmentForm.fileId)
    if (blob) {
      // 使用 LuckyExcel 解析 Blob
      LuckyExcel.transformExcelToLucky(blob, function(exportJson, luckysheetfile){
        if(exportJson.sheets==null || exportJson.sheets.length==0){
            console.warn("读取excel文件内容失败!")
            return
        }
        
        // 初始化 Luckysheet (预览模式)
        if (window.luckysheet) {
          // 销毁旧实例
          window.luckysheet.destroy()
          
          window.luckysheet.create({
            container: 'luckysheet-equipment-preview', // 容器 id
            data: exportJson.sheets,
            title: exportJson.info.name,
            lang: 'zh',
            showinfobar: false,
            showtoolbar: false, // 隐藏工具栏
            showsheetbar: true,
            sheetFormulaBar: false, // 隐藏公式栏
            enableAddRow: false,
            enableAddBackTop: false,
            allowEdit: false, // 关闭编辑，仅预览
            allowCopy: false,
            defaultRowHeight: 24,
            defaultColWidth: 80
          })
        }
      })
    } else {
      console.warn('No excel blob returned for equipment preview')
    }
  } catch (e) {
    console.error('Load equipment excel error:', e)
  } finally {
    equipmentLoading.value = false
  }
}
// 关闭设备使用模态框 - 新增清理Luckysheet实例
const closeEquipmentModal = () => {
  equipmentModalVisible.value = false
  // 清理Luckysheet实例
  if (window.luckysheet) {
    try {
      window.luckysheet.destroy()
    } catch (e) {
      console.warn('Luckysheet destroy error:', e)
    }
  }
  resetEquipmentForm()
}

// 重置设备表单
const resetEquipmentForm = () => {
  equipmentForm.fileId = null
  equipmentForm.projectNo = ''
  equipmentForm.useEquipment = ''
  currentEquipmentRecord.value = null
}

// 保存设备使用信息
const saveEquipmentUsage = async () => {
  console.log('开始保存设备使用信息', equipmentForm)
  if (!equipmentForm.fileId || !equipmentForm.projectNo || !equipmentForm.useEquipment) {
    ElMessage.error('请填写完整的设备使用信息')
    return
  }

  try {
    isSavingEquipment.value = true // 设置保存状态为true
    console.log('发送API请求:', {
      fileId: equipmentForm.fileId,
      projectNo: equipmentForm.projectNo,
      useEquipment: equipmentForm.useEquipment
    })
    
    const response = await addEquipmentUsage({
      fileId: equipmentForm.fileId,
      projectNo: equipmentForm.projectNo,
      useEquipment: equipmentForm.useEquipment
    })
    
    console.log('API响应完整信息:', response)
    console.log('API响应code:', response?.code)
    
    // 检查响应结构，兼容不同的响应格式
    const isSuccess = response?.code === 200 || response?.success === true || response?.status === 'success'
    
    if (isSuccess) {
      console.log('保存成功，显示提示信息')
      // 先显示成功提示，再进行后续操作
           ElMessage.success('设备使用信息保存成功')
      
      console.log('关闭设备使用模态框')
      closeEquipmentModal()
      
      // 刷新数据或更新当前记录
      if (currentEquipmentRecord.value) {
        currentEquipmentRecord.value.useEquipment = equipmentForm.useEquipment
        console.log('更新当前记录的设备使用信息:', currentEquipmentRecord.value)
      }
      
      console.log('跳转到标准数据库管理页面，设置currentView为standard')
      // 使用setTimeout确保页面切换能被正确执行
      setTimeout(() => {
        currentView.value = 'standard'
      }, 100)
    } else {
      console.log('保存失败，显示错误信息')
      ElMessage.error(response?.message || '保存失败')
    }
  } catch (error) {
    console.error('保存设备使用信息失败:', error)
    ElMessage.error('保存失败，请重试')
  } finally {
    console.log('设置保存状态为false')
    isSavingEquipment.value = false // 无论成功失败，都将保存状态设置为false
  }
}

// 1. 路由与基础状态
const router = useRouter();
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{"user_name":"","role":1}'));
// 管理员不应看到“标准数据库”，默认进入系统管理
const currentView = ref(userInfo.value?.role === 1 ? 'system' : 'standard');
// sidebar collapsed state
const sidebarCollapsed = ref(false);

const normalizeUserPassword = (user) => {
  if (!user || typeof user !== 'object') return user;
  const password =
    user.password ??
    user.Password ??
    user.user_password ??
    user.userPassword ??
    user.user_pass ??
    user.userPass ??
    user.user_pwd ??
    user.userPwd ??
    user.user_pw ??
    user.userPw ??
    user.pwd ??
    user.Pwd ??
    user.passwd ??
    user.passWord ??
    user.initial_password ??
    user.init_password ??
    user.PASSWORD;
  return { ...user, password };
};

const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value;
  // 同步更新 body 的 class，用于 CSS 选择器
  if (sidebarCollapsed.value) {
    document.body.classList.add('sidebar-collapsed');
  } else {
    document.body.classList.remove('sidebar-collapsed');
  }
};

// 2. 标准列表（分页组件内加载）
const errorList = ref([]); // 报错信息列表
// 详情模态状态
const detailModalVisible = ref(false);
const detailData = ref(null);
const detailLoading = ref(false);

// 新增/编辑标准模态相关
const standardModalVisible = ref(false);
const isEditingStandard = ref(false);
const standardForm = reactive({ standard_no: '', standard_name: '', appendices: [{ appendix_id: '', appendix_data: '' }] });

// 监听模态框关闭，清理 Luckysheet 实例及残留 DOM
watch(standardModalVisible, (newVal) => {
  if (!newVal) {
    if (window.luckysheet) {
      try {
        // 尝试销毁实例
        if (typeof window.luckysheet.destroy === 'function') {
          window.luckysheet.destroy();
        } else {
          // 如果没有 destroy 方法，尝试手动退出编辑模式或清理
          window.luckysheet.exitEditMode();
        }
      } catch (e) {
        console.warn('Luckysheet destroy error:', e);
      }
    }
    // 强制清理 Luckysheet 可能遗留在 body 上的全局元素（如工具栏提示、下拉菜单等）
    const lingeringSelectors = [
      '.luckysheet-input-box',
      '.luckysheet-cols-menu',
      '.luckysheet-context-menu',
      '.luckysheet-modal-dialog-mask',
      '.luckysheet-modal-dialog',
      '.luckysheet-tooltip',
      '.luckysheet-toolbar-menu',
      '#luckysheet-input-box-index'
    ];
    lingeringSelectors.forEach(selector => {
      document.querySelectorAll(selector).forEach(el => el.remove());
    });
  }
});
const handlePasswordChangeSuccess = () => {
  // 显示成功消息
  showSuccessToast.value = true;
  successToastMsg.value = '密码修改成功';
  
  // 3秒后隐藏提示并返回首页
  setTimeout(() => {
    showSuccessToast.value = false;
    currentView.value = 'home';
  }, 3000);
};
// 通用确认弹窗状态（用于删除等危险操作）
const confirmModalVisible = ref(false);
const confirmCallback = ref(null);

const showConfirm = (callback) => {
  confirmCallback.value = callback;
  confirmModalVisible.value = true;
};

const handleConfirmAction = async () => {
  if (confirmCallback.value) {
    await confirmCallback.value();
  }
  confirmModalVisible.value = false;
};

// 成功提示 Toast 状态
const showSuccessToast = ref(false);
const successToastMsg = ref('删除成功');

const triggerSuccessToast = (msg = '删除成功') => {
  successToastMsg.value = msg;
  showSuccessToast.value = true;
  setTimeout(() => {
    showSuccessToast.value = false;
  }, 3000);
};

// 3. 详情、编辑功能（预留）
const handleViewDetail = async (keyOrItem) => {
  // 兼容：分页组件直接传 item；旧逻辑传 standard_no/fileId/id
  const item = (keyOrItem && typeof keyOrItem === 'object')
    ? keyOrItem
    : null;
  if (!item) {
    alert('未找到标准信息');
    return;
  }

  const latest = await resolveLatestStandard(item)
  const fileId = latest.fileId ?? latest.id;
  if (fileId == null || fileId === '') {
    alert('无法获取文件ID(fileId)，无法查看详情');
    return;
  }
  
  // 打开模态
  detailModalVisible.value = true;
  detailLoading.value = true;
  detailData.value = { standard_no: latest.standard_no || item.standard_no || '预览' }; // 临时显示标题
  
  try {
    // 调用后端接口获取 Excel 流
    const blob = await exportExcel(fileId);
    if (blob) {
      // 使用 LuckyExcel 解析 Blob
      LuckyExcel.transformExcelToLucky(blob, function(exportJson, luckysheetfile){
        if(exportJson.sheets==null || exportJson.sheets.length==0){
            alert("读取excel文件内容失败!");
            return;
        }
        
        // 初始化 Luckysheet (预览模式)
        if (window.luckysheet) {
          // 销毁旧实例，防止冲突
          window.luckysheet.destroy();
          
          window.luckysheet.create({
            container: 'luckysheet-preview', // 容器 id
            data: exportJson.sheets,
            title: exportJson.info.name,
            lang: 'zh',
            showinfobar: false,
            showtoolbar: false, // 隐藏工具栏
            showsheetbar: true,
            showstatisticBar: false,
            sheetFormulaBar: false, // 隐藏公式栏
            enableAddRow: false,
            enableAddBackTop: false,
            allowEdit: false, // 关闭编辑，仅预览
            allowCopy: false,
            defaultRowHeight: 24,
            defaultColWidth: 80
          });
        }
      });
    } else {
      alert('文件加载失败');
    }
  } catch (e) {
    console.error(e);
    alert('加载 Excel 失败');
  } finally {
    detailLoading.value = false;
  }
};

const closeDetailModal = () => {
  detailModalVisible.value = false;
  detailData.value = null;
};
const openNewStandard = () => {
  isEditingStandard.value = false;
  selectedFile.value = null;
  standardForm.standard_no = '';
  standardForm.standard_name = '';
  standardForm.appendices = [{ appendix_id: '', appendix_data: '' }];
  standardModalVisible.value = true;
};

const currentStandardId = ref(null); // 保存当前编辑的标准ID (fileId)

const handleEdit = async (item) => {
  if (!item || typeof item !== 'object') {
    alert('未找到要编辑的标准');
    return;
  }
  if (!item) {
    alert('未找到要编辑的标准');
    return;
  }
  const latest = await resolveLatestStandard(item)
  currentStandardId.value = latest.fileId ?? latest.id; // 保存最新 fileId
  if (currentStandardId.value == null || currentStandardId.value === '') {
    alert('无法获取文件ID(fileId)，无法编辑');
    return;
  }
  isEditingStandard.value = true;
  standardForm.standard_no = latest.standard_no || item.standard_no || '';
  standardForm.standard_name = latest.standard_name || item.standard_name || '';
  
  standardModalVisible.value = true;

  // 加载 Excel 数据并初始化 Luckysheet
  try {
    const blob = await exportExcel(currentStandardId.value);
    if (blob) {
      // 使用 LuckyExcel 解析 Blob
      LuckyExcel.transformExcelToLucky(blob, function(exportJson, luckysheetfile){
        if(exportJson.sheets==null || exportJson.sheets.length==0){
            alert("读取excel文件内容失败!");
            return;
        }
        
        // 初始化 Luckysheet
        if (window.luckysheet) {
          // 销毁旧实例
          window.luckysheet.destroy();
          
          window.luckysheet.create({
            container: 'luckysheet', // 容器 id
            data: exportJson.sheets,
            title: exportJson.info.name,
            lang: 'zh',
            showinfobar: false, // 隐藏顶部信息栏
            showtoolbar: true,
            showsheetbar: true,
            showstatisticBar: true,
            sheetFormulaBar: true,
            enableAddRow: true,
            enableAddBackTop: true,
            // row: 30, // 移除固定行数
            // column: 20, // 移除固定列数
            defaultRowHeight: 24, // 默认行高
            defaultColWidth: 80, // 默认列宽
          });
        }
      });
    } else {
      alert('文件加载失败');
    }
  } catch (e) {
    console.error(e);
    alert('加载 Excel 失败');
  }
};

const fileInput = ref(null);
const selectedFile = ref(null);

const triggerFileInput = () => {
  fileInput.value.click();
};

const handleFileChange = (event) => {
  const file = event.target.files[0];
  if (file) {
    selectedFile.value = file;
  }
  // 关键：清空 input 的 value，确保再次选择同名文件也能触发 change
  // （例如：删除旧文件后重新上传同一个 Excel）
  if (event?.target) event.target.value = '';
};

const handleDrop = (event) => {
  const file = event.dataTransfer.files[0];
  if (file && (file.name.endsWith('.xlsx') || file.name.endsWith('.xls'))) {
    selectedFile.value = file;
  } else {
    alert('请上传 Excel 文件');
  }
};

const downloadCurrentExcel = async () => {
  try {
    const fileId = currentStandardId.value;
    if (fileId == null || fileId === '') {
      alert('无法获取文件ID(fileId)，下载失败');
      return;
    }
    const blob = await exportExcel(fileId);
    if (blob) {
      // 创建下载链接
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `${standardForm.standard_no}.xlsx`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
    } else {
      alert('下载失败');
    }
  } catch (e) {
    console.error(e);
    alert('下载出错');
  }
};

const submitStandard = async () => {
  // 新增模式：使用文件上传
  if (!isEditingStandard.value) {
    const file = selectedFile.value;
    if (!file) {
      alert('请选择要上传的 Excel 文件');
      return;
    }
    
    const formData = new FormData();
    formData.append('file', file);
    
    try {
      const res = await uploadExcel(formData);
      if (res.code === 200) {
        triggerSuccessToast('上传成功');
        standardModalVisible.value = false;
        selectedFile.value = null;
        if (fileInput.value) fileInput.value.value = '';
        await refreshStandardList(); // 刷新分页列表
      } else {
        alert('上传失败：' + (res.message || '未知错误'));
      }
    } catch (e) {
      alert('网络错误，上传失败');
    }
    return;
  }

  // 编辑模式：按接口规范“先删除旧 fileId 相关内容，再上传新的 Excel 二进制流”
  const sheetData = window.luckysheet?.getAllSheets?.() || [];
  
  // 1. 删除旧文件
  try {
    if (!currentStandardId.value) {
      alert('无法获取文件ID，无法执行更新');
      return;
    }
    const delRes = await deleteFile(currentStandardId.value);
    if (delRes.code !== 200) {
      alert('删除旧文件失败：' + (delRes.message || '未知错误'));
      return;
    }
  } catch (e) {
    alert('网络错误，删除旧文件失败');
    return;
  }

  // 2. 上传新文件
  const formData = new FormData();
  try {
    const excelBlob = await transformLuckyToExcel(sheetData);
    const fileName = `${standardForm.standard_no || 'updated'}_${Date.now()}.xlsx`;
    formData.append('file', excelBlob, fileName);
  } catch (e) {
    console.error(e);
    alert('导出Excel失败，无法上传保存');
    return;
  }

  try {
    // 复用 uploadExcel 接口
    const res = await uploadExcel(formData);
    if (res.code === 200) {
      triggerSuccessToast('修改保存成功');
      standardModalVisible.value = false;
      // 编辑完成后刷新标准列表，重新获取所有fileId和信息
      const oldStandardNo = standardForm.standard_no;
      // 先清除该标准缓存，再整体刷新（确保新 fileId 被拉取到）
      if (oldStandardNo && standardNoListRef.value) {
        standardNoListRef.value.invalidateDetailCache?.(oldStandardNo);
      }
      await refreshStandardList();
      // 重置编辑状态
      isEditingStandard.value = false;
      currentStandardId.value = null;
    } else {
      alert('修改失败：' + (res.message || '未知错误'));
    }
  } catch (e) {
    alert('网络错误，请稍后重试');
  }
};

// 报错处理：统一归一化状态（0=未处理，1=已处理），兼容后端字段名/类型差异
const normalizeErrorStatus = (item) => {
  const isProcessed = (raw) => {
    if (raw === 1 || raw === '1' || raw === true || raw === 'true') return true
    if (raw === 0 || raw === '0' || raw === false || raw === 'false' || raw == null) return false

    const s = String(raw).trim()
    if (s === '1') return true
    if (s === '0' || s === '') return false

    // 兼容中文状态
    if (s.includes('已处理') || s.includes('已提交') || s.includes('处理完成') || s.includes('完成')) return true
    if (s.includes('未处理') || s.includes('待处理') || s.includes('未提交')) return false

    const n = Number(s)
    if (!Number.isNaN(n)) return n === 1
    return false
  }

  const candidates = [
    item?.error_status,
    item?.errorStatus,
    item?.status,
    item?.error_state,
    item?.errorState,
    item?.handled,
    item?.isHandled
  ]

  return candidates.some(isProcessed) ? 1 : 0
}

const loadErrorMessages = async () => {
  try {
    // 调用后端接口获取报错信息列表
    const res = await getErrorMessages();
    if (res.code === 200) {
      const data = res.data
      const list = Array.isArray(data) ? data : (data ? [data] : [])
      errorList.value = list.map((item) => {
        const normalized = normalizeErrorStatus(item)
        return { ...item, error_status: normalized, status: normalized }
      })
    } else {
      alert('获取报错信息失败：' + (res.message || '未知错误'));
    }
  } catch (e) {
    alert('网络错误，获取报错信息失败');
    console.error('获取报错信息失败：', e);
  }
};

const getErrorStatus = (item) => normalizeErrorStatus(item)

const openErrorManagement = async () => {
  currentView.value = 'error';
  await loadErrorMessages();
};

// 根据 ErrorController：处理后 status 从 0 -> 1
const confirmModifyError = async (item) => {
  const errorId = item?.error_id ?? item?.errorId ?? item?.id;
  if (errorId == null || errorId === '') {
    alert('缺少 error_id，无法确认修改');
    return;
  }
  try {
    const res = await submitError(errorId);
    if (res.code === 200) {
      triggerSuccessToast(`报错【${item?.standard_no || ''}】已处理`);
      // 立即更新本地状态，确保界面及时反映
      const index = errorList.value.findIndex(
        m => (m.error_id ?? m.errorId ?? m.id) === errorId
      );
      if (index !== -1) {
        errorList.value[index].error_status = 1;
        errorList.value[index].status = 1;
      }
      await loadErrorMessages();
    } else {
      alert('提交失败：' + (res.message || '未知错误'));
    }
  } catch (e) {
    alert('网络错误，提交失败');
  }
};

const confirmDeleteError = async (item) => {
  const errorId = item?.error_id ?? item?.errorId ?? item?.id;
  if (errorId == null || errorId === '') {
    alert('缺少 error_id，无法删除');
    return;
  }
  showConfirm(async () => {
    try {
      const res = await deleteError(errorId);
      if (res.code === 200) {
        triggerSuccessToast('删除成功');
        await loadErrorMessages();
      } else {
        alert('删除失败：' + (res.message || '未知错误'));
      }
    } catch (e) {
      alert('网络错误，删除失败');
    }
  });
};

// ---- 管理员账户管理（system 页面） ----
const users = ref([]);
const usersLoading = ref(false);
const roles = ref([]);

// 新增用户：不允许创建“管理员”角色账号
const addRoleOptions = computed(() => {
  const list = Array.isArray(roles.value) ? roles.value : [];
  return list.filter((r) => {
    const value = Number(r?.value ?? r?.role ?? r?.id);
    const label = String(r?.label ?? r?.name ?? '').trim();
    return value !== 1 && label !== '管理员';
  });
});

const addModalVisible = ref(false);
const addForm = reactive({ user_id: '', user_name: '', password: '', role: '' });

const pwdModalVisible = ref(false);
const pwdForm = reactive({ user_id: '', new_password: '' });

const loadUsers = async () => {
  usersLoading.value = true;
  try {
    const res = await checkCount();
    if (res.code === 200) {
      const list = Array.isArray(res.counts) ? res.counts : [];
      users.value = list.map(normalizeUserPassword);
    } else {
      alert('获取用户列表失败：' + (res.message || '未知错误'));
    }
    // 同步加载角色表
    try {
      const r = await getRoles();
      if (r.code === 200) roles.value = r.data || [];
    } catch (e) {
      // ignore
    }
  } catch (e) {
    alert('网络错误，获取用户列表失败');
  } finally {
    usersLoading.value = false;
  }
};

const openAddModal = () => {
  addForm.user_id = '';
  addForm.user_name = '';
  addForm.password = '';
  addForm.role = '';
  // 确保角色列表已加载（如果尚未加载则从后端获取）
  (async () => {
    try {
      if (!roles.value || roles.value.length === 0) {
        const r = await getRoles();
        if (r && r.code === 200) roles.value = r.data || [];
      }
    } catch (e) {
      // ignore - 保持默认角色值
    } finally {
      addModalVisible.value = true;
    }
  })();
};

const submitAdd = async () => {
  try {
    if (!addForm.user_id || !String(addForm.user_id).trim()) {
      alert('请输入用户ID');
      return;
    }
    if (!addForm.user_name || !String(addForm.user_name).trim()) {
      alert('请输入用户名');
      return;
    }
    if (!addForm.password || !String(addForm.password).trim()) {
      alert('请设置初始密码');
      return;
    }
    // 前端校验：必须选择角色
    if (addForm.role === '' || addForm.role === null || addForm.role === undefined) {
      alert('请选择角色');
      return;
    }
    const res = await addCount({
      user_id: String(addForm.user_id).trim(),
      user_name: String(addForm.user_name).trim(),
      password: String(addForm.password),
      role: Number(addForm.role)
    });
    if (res.code === 200) {
      triggerSuccessToast('添加成功');
      addModalVisible.value = false;
      await loadUsers();
    } else {
      alert('添加失败：' + (res.message || '未知错误'));
    }
  } catch (e) {
    alert('网络错误，添加失败');
  }
};

const doDeleteUser = (user) => {
  showConfirm(async () => {
    try {
      const res = await deleteCount({ user_id: user.user_id });
      if (res.code === 200) {
        triggerSuccessToast();
        await loadUsers();
      } else {
        alert('删除失败：' + (res.message || '未知错误'));
      }
    } catch (e) {
      alert('网络错误，删除失败');
    }
  });
};

const openChangePwd = (user) => {
  pwdForm.user_id = user.user_id;
  pwdForm.new_password = '';
  pwdModalVisible.value = true;
};

// 查看用户只读模态
const viewModalVisible = ref(false);
const viewUser = ref(null);
const openViewUser = (user) => {
  viewUser.value = normalizeUserPassword(user);
  viewModalVisible.value = true;
};

const closeViewUser = () => {
  viewModalVisible.value = false;
  viewUser.value = null;
};

const submitChangePwd = async () => {
  try {
    const res = await changePassword({ user_id: pwdForm.user_id, new_password: pwdForm.new_password });
    if (res.code === 200) {
      triggerSuccessToast('密码修改成功');
      pwdModalVisible.value = false;
    } else {
      alert('修改失败：' + (res.message || '未知错误'));
    }
  } catch (e) {
    alert('网络错误，修改失败');
  }
};

// admin helpers
const adminSearch = ref('');
const filteredUsers = computed(() => {
  if (!adminSearch.value) return users.value;
  return users.value.filter(u => u.user_name.toLowerCase().includes(adminSearch.value.toLowerCase()));
});

const roleLabel = (role) => {
  const r = roles.value.find(x => x.value === role);
  return r ? r.label : (role === 1 ? '管理员' : '未知');
};

// 4. 退出登录功能
const handleLogout = () => {
  localStorage.removeItem('userInfo'); // 清除本地用户信息
  router.push('/login'); // 跳转到登录页
};

// 5. 修改密码功能（补充完整状态变量）
// 密码表单数据（与后端接口参数一致）
const passwordForm = reactive({
  Old_password: '', // 旧密码
  New_password: ''  // 新密码
});
const confirmPassword = ref(''); // 确认新密码（前端校验用）
const confirmError = ref(''); // 两次密码不一致的错误提示
const errorMsg = ref(''); // 接口错误提示
const successMsg = ref(''); // 成功提示
const isLoading = ref(false); // 修改密码按钮加载状态

// 密码显示/隐藏控制
const showOldPwd = ref(false);
const showNewPwd = ref(false);
const showConfirmPwd = ref(false);

// 密码强度计算
const passwordStrength = computed(() => {
  const pwd = passwordForm.New_password;
  if (!pwd) return { level: '', text: '', percent: 0 };
  
  let score = 0;
  if (pwd.length >= 6) score += 1;
  if (pwd.length >= 10) score += 1;
  if (/[a-z]/.test(pwd) && /[A-Z]/.test(pwd)) score += 1;
  if (/\d/.test(pwd)) score += 1;
  if (/[!@#$%^&*(),.?":{}|<>]/.test(pwd)) score += 1;
  
  if (score <= 1) return { level: 'weak', text: '弱', percent: 25 };
  if (score <= 2) return { level: 'fair', text: '一般', percent: 50 };
  if (score <= 3) return { level: 'good', text: '良好', percent: 75 };
  return { level: 'strong', text: '强', percent: 100 };
});

// 监听密码字段变化，实时验证密码一致性
watch(
  [() => passwordForm.New_password, confirmPassword],
  ([newPwd, confirmPwd]) => {
    if (confirmPwd && newPwd !== confirmPwd) {
      confirmError.value = '两次输入的新密码不一致';
    } else {
      confirmError.value = '';
    }
  }
);

// 处理修改密码（对接后端接口：POST /user/password）
const handleUpdatePassword = async () => {
  try {
    isLoading.value = true;
    errorMsg.value = '';
    successMsg.value = '';

    // 获取用户ID（从userInfo中获取，优先使用user_id，如果没有则使用user_name）
    const userId = userInfo.value.user_id || userInfo.value.user_name;
    if (!userId) {
      errorMsg.value = '未获取到用户信息，请重新登录';
      isLoading.value = false;
      return;
    }

    // 前端预校验：两次密码是否一致
    if (passwordForm.New_password !== confirmPassword.value) {
      confirmError.value = '两次输入的新密码不一致';
      isLoading.value = false;
      return;
    }

    // 调用后端修改密码接口（参数名需要与后端一致：user_id, old_password, new_password）
    const response = await updatePasswordApi({
      user_id: userId,
      old_password: passwordForm.Old_password,
      new_password: passwordForm.New_password
    });
    if (response.code === 200) {
      successMsg.value = '密码修改成功！3秒后返回首页';
      // 清空表单
      passwordForm.Old_password = '';
      passwordForm.New_password = '';
      confirmPassword.value = '';
      // 3秒后自动返回首页
      setTimeout(() => {
        currentView.value = 'home';
      }, 3000);
    } else {
      errorMsg.value = response.message || '修改失败，请重试';
    }
  } catch (error) {
    errorMsg.value = error?.message || '网络错误，请检查接口地址或后端服务是否正常';
  } finally {
    isLoading.value = false; // 结束加载
  }
};

const doDeleteStandard = (item) => {
  showConfirm(async () => {
    try {
      let fileId = item?.fileId ?? item?.id

      // 某些行可能还没补全 fileId（仅有 standard_no），这里做一次兜底查询
      if (fileId == null || fileId === '') {
        const standardNo = item?.standard_no
        if (!standardNo) {
          alert('缺少标准编号，无法删除')
          return
        }
        const lookup = await searchStandards(standardNo)
        if (lookup?.code === 200 && lookup?.data) {
          fileId = lookup.data?.fileId ?? lookup.data?.id
        }
      }

      if (fileId == null || fileId === '') {
        alert('无法获取文件ID(fileId)，删除失败')
        return
      }

      // 后端删除逻辑在 ErrorController：DELETE /error/delete_file/{fileId}
      const res = await deleteFile(fileId)
      if (res.code === 200) {
        triggerSuccessToast('删除成功')
        await refreshStandardList()
      } else {
        alert('删除失败：' + (res.message || '未知错误'))
      }
    } catch (e) {
      alert('网络错误，删除失败')
    }
  })
}

const doSendError = async (msg) => {
  try {
    const res = await sendErrorMessage({
      standard_no: msg.standard_no,
      standard_name: msg.standard_name,
      error_info: msg.error_info || msg.error_desc || '人工发送'
    });
    if (res.code === 200) {
      triggerSuccessToast('发送成功');
    } else {
      alert('发送失败：' + (res.message || '未知错误'));
    }
  } catch (e) {
    alert('网络错误，发送失败');
  }
};

const sendModalVisible = ref(false);
const sendForm = reactive({ standard_no: '', standard_name: '', error_info: '' });
const sendLoading = ref(false);

const openSendModal = async (msg) => {
  console.log('openSendModal called', msg);
  if (!msg) {
    alert('错误：未获取到标准信息');
    return;
  }
  sendForm.standard_no = msg.standard_no || '';
  sendForm.standard_name = msg.standard_name || msg.standardName || '';
  sendForm.error_info = ''; // Reset description for new report
  sendModalVisible.value = true;
  
  // Load Excel for preview
  sendLoading.value = true;
  try {
    // 兼容后端返回字段：优先 fileId，其次 id
    const fileId = msg.fileId ?? msg.id;
    if (fileId == null || fileId === '') {
      alert('无法获取文件ID(fileId)，无法加载标准文件预览');
      return;
    }
    console.log('Fetching excel for fileId:', fileId);
    const blob = await exportExcel(fileId);
    if (blob) {
      // 使用 LuckyExcel 解析 Blob
      LuckyExcel.transformExcelToLucky(blob, function(exportJson, luckysheetfile){
        if(exportJson.sheets==null || exportJson.sheets.length==0){
            alert("读取excel文件内容失败!");
            return;
        }
        
        // 初始化 Luckysheet (预览模式)
        if (window.luckysheet) {
          // 销毁旧实例
          window.luckysheet.destroy();
          
          window.luckysheet.create({
            container: 'luckysheet-send-preview', // 容器 id
            data: exportJson.sheets,
            title: exportJson.info.name,
            lang: 'zh',
            showinfobar: false,
            showtoolbar: false, // 隐藏工具栏
            showsheetbar: true,
            showstatisticBar: false,
            sheetFormulaBar: false, // 隐藏公式栏
            enableAddRow: false,
            enableAddBackTop: false,
            allowEdit: false, // 关闭编辑，仅预览
            allowCopy: false,
            defaultRowHeight: 24,
            defaultColWidth: 80
          });
        }
      });
    } else {
      console.warn('No excel blob returned');
      alert('无法加载标准文件预览');
    }
  } catch (e) {
    console.error('Load excel error:', e);
    alert('加载 Excel 失败: ' + (e.message || '未知错误'));
  } finally {
    sendLoading.value = false;
  }
};

const confirmSendError = async () => {
  if (!sendForm.standard_no.trim()) {
    alert('缺少标准编号');
    return;
  }
  if (!sendForm.standard_name.trim()) {
    alert('缺少标准名称');
    return;
  }
  if (!sendForm.error_info.trim()) {
    alert('请填写问题描述');
    return;
  }
  try {
    const res = await sendErrorMessage({
      standard_no: sendForm.standard_no,
      standard_name: sendForm.standard_name,
      error_info: sendForm.error_info
    });
    if (res.code === 200) {
      triggerSuccessToast('报错已提交');
      sendModalVisible.value = false;
    } else {
      alert('提交失败：' + (res.message || '未知错误'));
    }
  } catch (e) {
    alert('网络错误，提交失败');
  }
};

const viewErrorDescVisible = ref(false);
const currentErrorDesc = ref({});

const openErrorDesc = (item) => {
  currentErrorDesc.value = item;
  viewErrorDescVisible.value = true;
};
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}
.modal-window {
  background: #fff;
  width: 760px;
  max-width: 95%;
  border-radius: 6px;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.25);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  max-height: 85vh;
}
/* portrait modal used for detail view: taller than wide, centered and responsive */
/* portrait modal used for detail view: taller than wide, centered and responsive */
.modal-portrait {
  width: 520px;
  /* allow height to grow/shrink with content, but cap at viewport */
  height: auto;
  max-width: 94%;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
}
/* Excel Preview Modal */
.modal-excel {
  width: 90vw;
  height: 85vh;
  max-width: 1200px;
  display: flex;
  flex-direction: column;
}
.modal-excel .modal-body {
  padding: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden; /* Prevent double scrollbars */
  max-height: none;
}
/* Force font consistency in Excel preview */
:deep(.vue-office-excel), :deep(.vue-office-excel *) {
  font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "微软雅黑", Arial, sans-serif !important;
  /* 解决字体不统一问题：强制统一字体大小 */
  font-size: 14px !important;
  /* 关键：禁止任何形式的缩放，解决字体变小问题 */
  transform: none !important;
  -webkit-transform: none !important;
  zoom: 1 !important;
}
/* 针对单元格内容的特殊处理 */
:deep(.vue-office-excel td) {
  white-space: normal !important; /* 允许换行 */
  word-break: break-all !important; /* 允许单词内换行 */
  line-height: 1.4 !important; /* 统一行高 */
  /* 确保内容不被裁剪 */
  overflow: visible !important;
}

.cell-preview-bar {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 12px;
  border-top: 1px solid #e5e7eb;
  background: #f8fafc;
  font-size: 13px;
  line-height: 1.5;
  max-height: 120px;
  overflow: hidden;
}
.cell-preview-label {
  color: #6b7280;
  flex-shrink: 0;
}
.cell-preview-text {
  color: #111827;
  flex: 1;
  overflow: auto;
  max-height: 96px;
  word-break: break-all;
  white-space: pre-wrap;
}

/* different modal sizes for various admin dialogs */
.modal-medium { width: 90%; max-width: 420px; min-height: auto; }
.modal-compact { width: 520px; }
.modal-fullscreen {
  width: 98vw;
  height: 95vh;
  max-width: none;
  max-height: none;
  display: flex;
  flex-direction: column;
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 18px;
  background: linear-gradient(120deg, #1d4ed8, #2563eb, #0ea5e9);
  color: #fff;
  border-bottom: none;
  box-shadow: 0 1px 0 rgba(255,255,255,0.08);
}
.modal-header h3 { margin: 0; font-size: 18px; color: #fff; font-weight: 600; letter-spacing: 0.2px; }
.modal-header svg { color: #fff; }
.modal-header .close-btn {
  color: #fff;
  background: rgba(255,255,255,0.12);
  border: 1px solid rgba(255,255,255,0.18);
  border-radius: 8px;
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}
.modal-header .close-btn:hover { background: rgba(255,255,255,0.2); }
.modal-header .close-btn svg path { stroke: currentColor; }
.header-primary-btn {
  background: #fff !important;
  color: #0b57d0 !important;
  border: 1px solid rgba(255,255,255,0.35);
  box-shadow: 0 4px 12px rgba(0,0,0,0.12), inset 0 1px 0 rgba(255,255,255,0.6);
}
.header-primary-btn:hover {
  background: #f3f7ff !important;
  color: #0a4ec0 !important;
}
/* .close-btn removed, using global style in home.css */
.modal-body {
  padding: 18px;
  max-height: 60vh;
  overflow: auto;
}
.modal-footer {
  padding: 12px 18px;
  border-top: 1px solid #eef2f6;
  text-align: right;
}
.modal-footer.modal-footer-centered { text-align: center; display:flex; justify-content:center; gap:12px; }
.add-modal-footer { display:flex; justify-content:center; gap:12px; padding-left:18px; }
.btn.success {
  background-color: var(--md-sys-color-secondary-container);
  color: var(--md-sys-color-on-secondary-container);
  border: none;
}
.btn.success:hover {
  background-color: #ced6ed;
}
.error-text { color: #dc2626; }

/* Excel-like table styling */
.excel-table { width: 100%; border-collapse: collapse; background: #fff; }
.excel-table th, .excel-table td {
  border: 1px solid #e6edf3;
  padding: 10px 12px;
  font-size: 14px;
  color: #1f2937;
}
.excel-table thead th { background: #f8fafc; font-weight: 600; }
.excel-table tbody tr:hover { background: #fbfdff; }

/* Confirm Modal Styling */
.modal-confirm {
  width: 420px;
  max-width: 90%;
  padding-bottom: 10px;
}
.modal-header.no-border { border-bottom: none; padding: 20px 20px 10px; }
.modal-footer.no-border { border-top: none; padding: 10px 20px 20px; }
.modal-footer-right { display: flex; justify-content: flex-end; gap: 12px; }

.confirm-body {
  display: flex;
  align-items: center;
  padding: 10px 20px 20px;
}
.warning-icon {
  width: 24px;
  height: 24px;
  background: #ff9900; /* Orange/Yellow warning color */
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 16px;
  margin-right: 12px;
  flex-shrink: 0;
}
.confirm-text {
  font-size: 14px;
  color: #606266;
  margin: 0;
}

.btn-cancel {
  background: transparent;
  border: none;
  color: var(--md-sys-color-primary);
}
.btn-cancel:hover {
  background-color: rgba(11, 87, 208, 0.08);
  color: var(--md-sys-color-primary);
}
.btn-confirm {
  background-color: var(--md-sys-color-error);
  border: none;
  color: #fff;
}
.btn-confirm:hover {
  background-color: var(--md-sys-color-error-hover);
}

/* Success Toast Styling - Moved to home.css for global consistency */
/* .success-toast removed to prevent conflict with global MD3 styles */


/* Admin area styling */
.admin-toolbar { margin: 12px 0 16px; }
.admin-table .result-table { width: 100%; border-collapse: collapse; background: #fff; }
.admin-table .result-table thead th { background: #f3f6f9; padding: 12px; color: #334155; text-align: left; }
.admin-table .result-table td { padding: 12px; border-bottom: 1px solid #eef2f6; }
.admin-table .result-table tr:hover td { background: #fbfdff; }

/* Upload Area Styling */
.upload-container {
  padding: 20px;
  display: flex;
  justify-content: center;
}
.upload-area {
  width: 100%;
  max-width: 400px;
  height: 200px;
  border: 2px dashed #c4c7c5;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: #f8f9fa;
}
.upload-area:hover {
  border-color: #0b57d0;
  background-color: #f0f4f9;
}
.hidden-input {
  display: none;
}
.upload-icon {
  color: #0b57d0;
  margin-bottom: 16px;
}
.upload-text {
  font-size: 16px;
  color: #1f1f1f;
  margin-bottom: 8px;
  font-weight: 500;
}
.file-name {
  color: #0b57d0;
  font-weight: 600;
}
.upload-hint {
  font-size: 12px;
  color: #747775;
}


.content-system { padding: 16px; }
.page-title { margin-bottom: 12px; }

.add-user-modal { width: 380px; }

/* Split Layout Modal */
.modal-split-layout {
  width: 95vw;
  height: 90vh;
  max-width: 1600px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.split-body {
  display: flex;
  flex: 1;
  padding: 0 !important; /* Override default modal-body padding */
  overflow: hidden;
  max-height: none !important; /* Override default modal-body max-height */
}

.preview-pane {
  flex: 1;
  border-right: 1px solid #e0e2e5;
  background: #f8f9fa;
  position: relative;
  overflow: hidden;
}

.form-pane {
  width: 400px;
  background: #fff;
  display: flex;
  flex-direction: column;
  padding: 24px;
  box-shadow: -4px 0 12px rgba(0,0,0,0.03);
  z-index: 10;
}

.form-header {
  margin-bottom: 24px;
}

.form-header h4 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 500;
  color: #1f1f1f;
}

.form-desc {
  margin: 0;
  font-size: 13px;
  color: #747775;
  line-height: 1.5;
}

.form-actions {
  margin-top: 24px;
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #747775;
  gap: 16px;
}


</style>