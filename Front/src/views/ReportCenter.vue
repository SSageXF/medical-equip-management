<template>
  <div class="report-center">
    <!-- 加载/错误提示 -->
    <div v-if="loading" class="loading-tip">加载中...</div>
    <div v-if="error && !loading" class="error-tip">{{ error }}</div>
    
    <!-- 核心内容区 -->
    <div class="standards-container" v-if="!loading && !error">
      <!-- 顶部操作栏：预览按钮 + 导出按钮 -->
      <div class="top-action-bar">
        <!-- 新增：预览所选数据按钮 -->
        <button 
          class="preview-selected-btn"
          :class="{ disabled: selectedProjects.length === 0 }"
          @click="openSelectedPreview"
          :disabled="selectedProjects.length === 0"
          title="预览所选项目数据"
        >
          预览所选数据
        </button>
        
        <!-- 原有导出按钮 -->
        <button 
          class="export-btn"
          :class="{ disabled: selectedProjects.length === 0 }"
          @click="openExportModal"
          :disabled="selectedProjects.length === 0"
        >
          导出选中项目({{ selectedProjects.length }})
        </button>
      </div>

      <!-- 卡片滚动包装器 -->
      <div class="standards-scroll-wrapper">
        <div class="standards-scroll">
          <div class="standards-row" ref="standardsRow">
            <div 
              v-for="(standard, index) in standards" 
              :key="standard.fileId"
              class="standard-card"
            >
              <div class="standard-info">
                <div class="standard-no">{{ standard.standard_no }}</div>
                <div class="standard-name">
                  {{ standard.standard_name }}
                  <!-- 预览编辑按钮 -->
                  <button 
                    class="preview-btn" 
                    @click="openPreviewModal(standard)"
                    title="预览并编辑Excel数据"
                  >
                    预览编辑
                  </button>
                </div>
                <div class="import-time" v-if="standard.import_time">导入时间: {{ standard.import_time }}</div>
              </div>
              
              <!-- 展开/收起按钮 -->
              <button 
                class="toggle-items"
                @click="toggleItems(index)"
              >
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path 
                    :d="standard.showItems ? 'M18 15l-6-6-6 6' : 'M6 9l6 6 6-6'" 
                    stroke-linecap="round" stroke-linejoin="round"
                  />
                </svg>
              </button>
              
              <!-- 项目列表 -->
              <div 
                class="project-list" 
                v-if="standard.showItems"
              >
                <div class="project-list-inner">
                  <div 
                    class="project-item"
                    v-for="project in standard.items"
                    :key="project.projectNo"
                  >
                    <input 
                      type="checkbox" 
                      :id="`${standard.fileId}-${project.projectNo}`"
                      v-model="selectedProjects"
                      :value="{ fileId: standard.fileId, projectNo: project.projectNo }"
                    >
                    <label :for="`${standard.fileId}-${project.projectNo}`">
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#2563eb" stroke-width="2" style="margin-right:4px;">
                        <path d="M3 6h18M3 12h18M3 18h18" stroke-linecap="round"/>
                      </svg>
                      <span class="project-no">{{ project.projectNo }}</span>
                      <span class="project-name">{{ project.projectName }}</span>
                    </label>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 左右滚动按钮 -->
        <button 
          class="scroll-btn left"
          @click="scrollStandards(-1)"
          :disabled="scrollPosition <= 0"
          v-show="isScrollable"
        >
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M15 18l-6-6 6-6" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        <button 
          class="scroll-btn right"
          @click="scrollStandards(1)"
          :disabled="scrollPosition >= maxScrollPosition"
          v-show="isScrollable"
        >
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 18l6-6-6-6" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
      </div>
      
      <!-- 粘性底部滚动条 -->
      <div class="sticky-bottom-area" v-show="isScrollable">
        <div class="standards-scrollbar">
          <div 
            class="scrollbar-thumb"
            :style="{ left: scrollbarPosition + '%' }"
            @mousedown="startDrag"
          ></div>
        </div>
      </div>
    </div>
    
    <!-- 导出配置弹窗 -->
    <div class="modal-overlay" v-if="exportModalVisible">
      <div class="export-modal">
        <div class="modal-header">
          <h3>导出配置</h3>
          <button class="close-btn" @click="closeExportModal">×</button>
        </div>
        <div class="modal-body">
          <div class="export-form">
            <div class="form-group">
              <label>导出名称</label>
              <input 
                type="text" 
                v-model="exportName"
                placeholder="请输入导出文件名称"
                maxlength="50"
              >
            </div>
            <div class="form-group">
              <label>选择导出字段</label>
              <div class="fields-selection">
                <label v-for="field in allFields" :key="field.value" class="field-checkbox">
                  <input 
                    type="checkbox" 
                    v-model="selectedFields"
                    :value="field.value"
                  >
                  {{ field.label }}
                </label>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn cancel" @click="closeExportModal">取消</button>
          <button 
            class="btn export"
            @click="confirmExport"
            :disabled="selectedFields.length === 0"
          >
            导出为Excel
          </button>
        </div>
      </div>
    </div>

    <!-- Excel预览编辑模态框 -->
    <div class="modal-overlay" v-if="previewModalVisible">
      <div class="modal-window modal-excel">
        <div class="modal-header">
          <h3>
            {{ previewData.standard_no }} - {{ previewData.standard_name }}
            <span class="preview-subtitle">{{ previewingProject?.projectName || '全量数据预览编辑' }}</span>
          </h3>
          <button class="close-btn" @click="closePreviewModal">×</button>
        </div>
        <div class="modal-body excel-body">
          <div v-if="previewLoading" class="loading-container">
            <svg class="spin" width="32" height="32" viewBox="0 0 24 24" fill="none">
              <circle cx="12" cy="12" r="10" stroke="#0b57d0" stroke-width="3" stroke-dasharray="31.4 31.4" stroke-linecap="round"/>
            </svg>
            <span>加载Excel数据中...</span>
          </div>
          <div v-else id="luckysheet-report-preview" class="excel-editor"></div>
        </div>
        <div class="modal-footer">
          <button class="btn cancel" @click="closePreviewModal">取消</button>
          <button class="btn export" @click="saveEditedExcel">保存修改</button>
        </div>
      </div>
    </div>

    <!-- 新增：所选数据预览模态框 -->
    <div class="modal-overlay" v-if="selectedPreviewVisible">
      <div class="export-modal">
        <div class="modal-header">
          <h3>所选项目数据预览</h3>
          <button class="close-btn" @click="closeSelectedPreview">×</button>
        </div>
        <div class="modal-body">
          <div class="preview-table-container">
            <table class="preview-table">
              <thead>
                <tr>
                  <th>项目编号</th>
                  <th>项目名称</th>
                  <th v-for="field in selectedFields" :key="field" v-if="field !== 'projectNo' && field !== 'projectName'">
                    {{ allFields.find(f => f.value === field)?.label }}
                  </th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in selectedPreviewData" :key="`${item.fileId}-${item.projectNo}`">
                  <td>{{ item.projectNo }}</td>
                  <td>{{ item.projectName }}</td>
                  <td v-for="field in selectedFields" :key="`${item.projectNo}-${field}`" v-if="field !== 'projectNo' && field !== 'projectName'">
                    {{ item[field] || '-' }}
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn cancel" @click="closeSelectedPreview">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue';
// 导入接口
import { getProjectList, exportSelectedProjects, exportExcel, deleteFile, uploadExcel } from '@/api/report';
import { useMock, mockGetProjectList, mockExportSelectedProjects } from '@/mock/reportMock';
// 导入Excel工具函数
import { transformLuckyToExcel, downloadFile } from '@/utils/excelHelper';

// 基础状态
const standards = ref([]);
const selectedProjects = ref([]);
const loading = ref(true);
const error = ref('');

// 滚动相关状态
const standardsRow = ref(null);
const scrollPosition = ref(0);
const scrollStep = 250;
const maxScrollPosition = ref(0);
const scrollbarPosition = ref(0);
const isDragging = ref(false);
const isScrollable = ref(false);

// 导出相关状态
const exportModalVisible = ref(false);
const exportName = ref('报表导出_' + new Date().toLocaleDateString());
const allFields = ref([
  { label: '项目编号', value: 'projectNo' },
  { label: '项目名称', value: 'projectName' },
  { label: '项目要求', value: 'projectRequirement' },
  { label: '使用设备', value: 'equipment' },
  { label: '项目方法', value: 'projectMethod' },
  { label: '标准编号', value: 'standardNo' },
  { label: '标准名称', value: 'standardName' }
]);
const selectedFields = ref(['projectNo', 'projectName', 'standardNo', 'standardName']);

// Excel预览编辑相关状态
const previewModalVisible = ref(false);
const previewLoading = ref(false);
const previewData = ref({});
const previewingProject = ref(null);
const currentFileId = ref('');

// 新增：所选数据预览相关状态
const selectedPreviewVisible = ref(false);
const selectedPreviewData = ref([]);

// ---------------- 核心业务逻辑 ----------------
// 获取项目数据
const fetchProjects = async () => {
  try {
    loading.value = true;
    const requestFn = useMock ? mockGetProjectList : getProjectList;
    const res = await requestFn();
    
    if (res.code === 200) {
      standards.value = groupProjectByFileId(res.data);
      standards.value.forEach(item => {
        item.showItems = false;
        item.isExpanded = false;
      });
    } else {
      error.value = res.message || (useMock ? '模拟数据加载失败' : '获取数据失败');
    }
  } catch (err) {
    error.value = useMock ? '模拟数据加载异常' : '网络错误，无法获取数据';
    console.error('获取项目数据失败：', err);
  } finally {
    loading.value = false;
    nextTick(checkScrollable);
  }
};

// 确认导出
const confirmExport = async () => {
  if (selectedProjects.value.length === 0) {
    alert('请至少选择一个项目');
    return;
  }

  try {
    const exportFn = useMock ? mockExportSelectedProjects : exportSelectedProjects;
    const blob = await exportFn(selectedProjects.value, selectedFields.value);
    downloadFile(blob, exportName.value);
    
    closeExportModal();
    selectedProjects.value = [];
  } catch (err) {
    const errMsg = useMock 
      ? '模拟导出异常' 
      : (err.response?.data?.message || err.message || '未知错误');
    alert(`导出失败: ${errMsg}`);
    console.error('导出失败：', err);
  }
};

// ---------------- 新增：所选数据预览逻辑 ----------------
const openSelectedPreview = () => {
  if (selectedProjects.value.length === 0) return;
  
  // 收集选中项目的完整数据
  const previewData = [];
  selectedProjects.value.forEach(sel => {
    const standard = standards.value.find(s => s.fileId === sel.fileId);
    if (standard) {
      const project = standard.items.find(p => p.projectNo === sel.projectNo);
      if (project) {
        previewData.push({
          fileId: standard.fileId,
          projectNo: project.projectNo,
          projectName: project.projectName,
          projectRequirement: project.projectRequirement,
          equipment: project.equipment,
          projectMethod: project.projectMethod,
          standardNo: standard.standard_no,
          standardName: standard.standard_name
        });
      }
    }
  });
  
  selectedPreviewData.value = previewData;
  selectedPreviewVisible.value = true;
};

const closeSelectedPreview = () => {
  selectedPreviewVisible.value = false;
  selectedPreviewData.value = [];
};

// ---------------- Excel预览编辑逻辑 ----------------
// 打开预览编辑模态框
const openPreviewModal = async (standard, project = null) => {
  previewData.value = standard;
  previewingProject.value = project;
  currentFileId.value = standard.fileId;
  previewModalVisible.value = true;
  previewLoading.value = true;

  try {
    // 获取Excel文件Blob
    const blob = await exportExcel(standard.fileId);
    if (blob) {
      // 转换Excel为Luckysheet数据并初始化编辑器
      window.LuckyExcel.transformExcelToLucky(blob, (exportJson) => {
        if (!exportJson || !exportJson.sheets || exportJson.sheets.length === 0) {
          alert("读取Excel失败，请检查文件格式");
          previewLoading.value = false;
          return;
        }
        // 销毁旧编辑器实例
        if (window.luckysheet) window.luckysheet.destroy();
        // 初始化Luckysheet编辑器
        window.luckysheet.create({
          container: 'luckysheet-report-preview',
          data: exportJson.sheets,
          title: exportJson.info.name || `${standard.standard_no}.xlsx`,
          lang: 'zh',
          showtoolbar: true, // 显示编辑工具栏
          showsheetbar: true, // 显示工作表切换栏
          showinfobar: true,
          allowEdit: true, // 允许编辑
          enableAddRow: true, // 允许新增行
          enableAddCol: true, // 允许新增列
          defaultRowHeight: 24,
          defaultColWidth: 80,
          cellUpdate: function() { /* 单元格修改监听 */ }
        });
      });
    }
  } catch (e) {
    console.error("Excel预览失败:", e);
    alert("加载Excel失败: " + (e.message || '未知错误'));
  } finally {
    previewLoading.value = false;
  }
};

// 关闭预览编辑模态框
const closePreviewModal = () => {
  previewModalVisible.value = false;
  if (window.luckysheet) {
    window.luckysheet.destroy(); // 销毁编辑器，释放资源
  }
  previewData.value = {};
  previewingProject.value = null;
};

// 保存编辑后的Excel
const saveEditedExcel = async () => {
  if (!window.luckysheet) {
    alert('无有效编辑数据');
    return;
  }
  
  try {
    previewLoading.value = true;
    // 1. 获取Luckysheet编辑后的数据
    const sheetData = window.luckysheet.getAllSheets();
    // 2. 转换为Excel Blob
    const blob = await transformLuckyToExcel(sheetData);
    // 3. 删除旧文件
    await deleteFile(currentFileId.value);
    // 4. 上传新文件
    const formData = new FormData();
    formData.append('file', blob, `${previewData.value.standard_no}_${new Date().getTime()}.xlsx`);
    const res = await uploadExcel(formData);
    
    if (res.code === 200) {
      alert("保存成功！");
      closePreviewModal();
      fetchProjects(); // 刷新报表数据
    } else {
      alert("保存失败: " + (res.message || '接口返回异常'));
    }
  } catch (e) {
    console.error("Excel保存失败:", e);
    alert("保存失败: " + (e.message || '未知错误'));
  } finally {
    previewLoading.value = false;
  }
};

// ---------------- 滚动交互逻辑 ----------------
const toggleItems = (index) => {
  standards.value[index].showItems = !standards.value[index].showItems;
  standards.value[index].isExpanded = standards.value[index].showItems;
  nextTick(() => {
    const cards = document.querySelectorAll('.standard-card');
    cards.forEach(card => {
      card.style.overflow = 'hidden';
    });
  });
};

const checkScrollable = () => {
  if (!standardsRow.value) return;
  const containerWidth = standardsRow.value.parentElement.clientWidth;
  const contentWidth = standardsRow.value.scrollWidth;
  isScrollable.value = contentWidth > containerWidth;
  maxScrollPosition.value = Math.max(0, contentWidth - containerWidth);
  updateScrollbarPosition();
};

const scrollStandards = (direction) => {
  if (!standardsRow.value || !isScrollable.value) return;
  const newPosition = scrollPosition.value + (direction * scrollStep);
  scrollPosition.value = Math.max(0, Math.min(newPosition, maxScrollPosition.value));
  standardsRow.value.scrollLeft = scrollPosition.value;
  updateScrollbarPosition();
};

const updateScrollbarPosition = () => {
  if (!standardsRow.value || !isScrollable.value) return;
  const maxPos = maxScrollPosition.value;
  scrollbarPosition.value = maxPos === 0 ? 0 : (scrollPosition.value / maxPos) * 100;
};

const startDrag = (e) => {
  e.preventDefault();
  if (!isScrollable.value) return;
  isDragging.value = true;
  const handleMouseMove = (e) => {
    if (!isDragging.value || !standardsRow.value) return;
    const scrollbar = document.querySelector('.standards-scrollbar');
    const rect = scrollbar.getBoundingClientRect();
    const percentage = ((e.clientX - rect.left) / rect.width) * 100;
    const maxPos = maxScrollPosition.value;
    scrollPosition.value = Math.max(0, Math.min((percentage / 100) * maxPos, maxPos));
    standardsRow.value.scrollLeft = scrollPosition.value;
    scrollbarPosition.value = percentage;
  };
  const handleMouseUp = () => {
    isDragging.value = false;
    document.removeEventListener('mousemove', handleMouseMove);
    document.removeEventListener('mouseup', handleMouseUp);
  };
  document.addEventListener('mousemove', handleMouseMove);
  document.addEventListener('mouseup', handleMouseUp);
};

// ---------------- 弹窗控制逻辑 ----------------
const openExportModal = () => {
  exportModalVisible.value = true;
};

const closeExportModal = () => {
  exportModalVisible.value = false;
};

// ---------------- 工具函数（数据分组） ----------------
const groupProjectByFileId = (data) => {
  const groupMap = {};
  data.forEach(item => {
    if (!groupMap[item.fileId]) {
      groupMap[item.fileId] = {
        fileId: item.fileId,
        standard_no: item.standardNo,
        standard_name: item.standardName,
        import_time: item.importTime,
        items: [],
        showItems: false
      };
    }
    groupMap[item.fileId].items.push({
      projectNo: item.projectNo,
      projectName: item.projectName,
      projectRequirement: item.projectRequirement,
      equipment: item.equipment,
      projectMethod: item.projectMethod
    });
  });
  return Object.values(groupMap);
};

// ---------------- 初始化与监听 ----------------
watch([], () => {
  nextTick(checkScrollable);
}, { flush: 'post' });

onMounted(() => {
  fetchProjects();
  nextTick(() => {
    if (standardsRow.value) {
      const observer = new ResizeObserver(checkScrollable);
      observer.observe(standardsRow.value.parentElement);
    }
  });
});
</script>

<style scoped>
/* 基础容器样式 */
.report-center {
  width: 98%;
  margin: 10px auto;
  font-family: 'Microsoft YaHei', sans-serif;
  position: relative;
  min-height: 400px;
}

.loading-tip, .error-tip {
  text-align: center;
  padding: 40px;
  font-size: 16px;
}

.error-tip {
  color: #e63946;
}

/* 顶部操作栏 */
.top-action-bar {
  width: calc(100% - 20px);
  margin: 0 auto 15px;
  display: flex;
  justify-content: flex-end;
}

/* 新增：预览所选数据按钮样式 */
.preview-selected-btn {
  background: #60a5fa;
  color: #fff;
  border: none;
  padding: 10px 20px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  margin-right: 10px; /* 与导出按钮间隔 */
  box-shadow: 0 2px 6px rgba(96, 165, 250, 0.2);
}

.preview-selected-btn.disabled,
.preview-selected-btn:disabled {
  background: #94a3b8;
  cursor: not-allowed;
  box-shadow: none;
}

.preview-selected-btn:hover:not(:disabled) {
  background: #3b82f6;
  box-shadow: 0 4px 10px rgba(59, 130, 246, 0.3);
  transform: translateY(-1px);
}

.export-btn {
  background: #2563eb;
  color: #fff;
  border: none;
  padding: 10px 20px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 2px 6px rgba(37, 99, 235, 0.2);
}

.export-btn.disabled, .export-btn:disabled {
  background: #94a3b8;
  cursor: not-allowed;
  box-shadow: none;
}

.export-btn:hover:not(:disabled) {
  background: #1d4ed8;
  box-shadow: 0 4px 10px rgba(37, 99, 235, 0.3);
  transform: translateY(-1px);
}

/* 卡片滚动容器 */
.standards-container {
  position: relative;
  margin-bottom: 15px;
  padding-bottom: 20px;
  box-sizing: border-box;
}

.standards-scroll-wrapper {
  position: relative;
  width: calc(100% - 20px);
  margin: 0 auto;
  overflow: hidden;
}

.standards-scroll {
  overflow: hidden;
  position: relative;
}

.standards-row {
  display: flex;
  gap: 20px;
  padding: 10px 0;
  transition: scroll-left 0.3s ease;
  overflow-x: hidden;
}

/* 标准卡片样式 */
.standard-card {
  min-width: 280px;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  overflow: hidden !important;
  transition: box-shadow 0.2s;
  flex-shrink: 0;
}

.standard-card:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.standard-info {
  margin-bottom: 12px;
}

.standard-no {
  font-weight: 600;
  color: #2563eb;
  font-size: 14px;
  margin-bottom: 4px;
}

.standard-name {
  color: #374151;
  font-size: 13px;
  margin-bottom: 6px;
  line-height: 1.4;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}

/* 预览编辑按钮样式 */
.preview-btn {
  margin-left: 8px;
  padding: 2px 6px;
  font-size: 12px;
  background: #3b82f6;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  height: 20px;
  line-height: 1;
}

.preview-btn:hover {
  background: #2563eb;
}

.import-time {
  color: #6b7280;
  font-size: 12px;
}

/* 展开/收起按钮 */
.toggle-items {
  background: transparent;
  border: none;
  cursor: pointer;
  color: #6b7280;
  margin-bottom: 10px;
  padding: 4px;
  border-radius: 4px;
  transition: background 0.2s;
}

.toggle-items:hover {
  background: #f3f4f6;
}

/* 项目列表样式 */
.project-list {
  border-top: 1px solid #f3f4f6;
  padding-top: 10px;
  width: 100%;
  box-sizing: border-box;
}

.project-list-inner {
  max-height: 180px;
  overflow-y: auto;
  padding-right: 4px;
  width: 100%;
  box-sizing: border-box;
}

/* 滚动条美化 */
.project-list-inner::-webkit-scrollbar {
  width: 4px;
}

.project-list-inner::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 2px;
}

.project-list-inner::-webkit-scrollbar-thumb {
  background: #94a3b8;
  border-radius: 2px;
}

.project-list-inner::-webkit-scrollbar-thumb:hover {
  background: #64748b;
}

.project-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  font-size: 13px;
  width: 100%;
  box-sizing: border-box;
}

.project-item input[type="checkbox"] {
  margin-right: 8px;
  width: 14px;
  height: 14px;
  cursor: pointer;
}

.project-no {
  color: #2563eb;
  font-weight: 500;
  min-width: 60px;
}

.project-name {
  color: #374151;
  flex: 1;
}

/* 左右滚动按钮 */
.scroll-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: none;
  background: rgba(255,255,255,0.8);
  box-shadow: 0 2px 6px rgba(0,0,0,0.1);
  cursor: pointer;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #374151;
}

.scroll-btn.left {
  left: 10px;
}

.scroll-btn.right {
  right: 10px;
}

.scroll-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

/* 粘性底部滚动条 */
.sticky-bottom-area {
  position: sticky;
  bottom: 0;
  width: calc(100% - 20px);
  margin: 10px auto 0;
  z-index: 5;
  background: #fff;
  padding: 5px 0;
  border-radius: 8px;
}

.standards-scrollbar {
  width: 100%;
  height: 6px;
  background: #f3f4f6;
  border-radius: 3px;
  position: relative;
  cursor: pointer;
}

.scrollbar-thumb {
  position: absolute;
  top: 0;
  width: 80px;
  height: 100%;
  background: #2563eb;
  border-radius: 3px;
  cursor: grab;
  transform: translateX(-50%);
}

.scrollbar-thumb:active {
  cursor: grabbing;
}

/* 弹窗通用样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.export-modal {
  width: 600px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.15);
}

.modal-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.preview-subtitle {
  font-weight: normal;
  margin-left: 10px;
  font-size: 14px;
  color: #6b7280;
}

.close-btn {
  background: transparent;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #6b7280;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: background 0.2s;
}

.close-btn:hover {
  background: #f3f4f6;
}

.modal-body {
  padding: 20px;
}

/* 新增：预览表格样式 */
.preview-table-container {
  max-height: 400px;
  overflow-y: auto;
  margin-top: 10px;
}

.preview-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.preview-table th,
.preview-table td {
  padding: 10px 12px;
  border: 1px solid #e5e7eb;
  text-align: left;
}

.preview-table th {
  background-color: #f9fafb;
  font-weight: 500;
  color: #374151;
  position: sticky;
  top: 0;
  z-index: 1;
}

.preview-table tr:nth-child(even) {
  background-color: #f9fafb;
}

/* Excel编辑模态框样式 */
.modal-excel {
  width: calc(100% - 40px);
  max-width: 1200px;
  height: calc(100% - 80px);
  display: flex;
  flex-direction: column;
}

.excel-body {
  padding: 0 !important;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.excel-editor {
  position: absolute;
  width: 100%;
  height: calc(100% - 100px);
}

/* 加载容器样式 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  gap: 10px;
  color: #6b7280;
}

.spin {
  animation: spin 1.5s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 导出表单样式 */
.export-form .form-group {
  margin-bottom: 16px;
}

.export-form label {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
  color: #374151;
  font-weight: 500;
}

.export-form input[type="text"] {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #d1d5db;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

.fields-selection {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.field-checkbox {
  display: flex;
  align-items: center;
  font-size: 13px;
  color: #374151;
  cursor: pointer;
}

.field-checkbox input[type="checkbox"] {
  margin-right: 6px;
  width: 14px;
  height: 14px;
}

.modal-footer {
  padding: 12px 20px;
  border-top: 1px solid #e5e7eb;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn {
  padding: 8px 16px;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  border: 1px solid transparent;
}

.btn.cancel {
  background: #f3f4f6;
  color: #374151;
}

.btn.cancel:hover {
  background: #e5e7eb;
}

.btn.export {
  background: #2563eb;
  color: #fff;
}

.btn.export:disabled {
  background: #94a3b8;
  cursor: not-allowed;
}

.btn.export:hover:not(:disabled) {
  background: #1d4ed8;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .sticky-bottom-area {
    width: calc(100% - 40px);
  }
  .standards-scroll-wrapper {
    width: calc(100% - 20px);
  }
  .top-action-bar {
    width: calc(100% - 40px);
    flex-direction: column;
    gap: 10px;
    align-items: flex-end;
  }
  .preview-selected-btn {
    margin-right: 0;
  }
  .modal-excel {
    width: calc(100% - 20px);
    height: calc(100% - 40px);
  }
}
</style>