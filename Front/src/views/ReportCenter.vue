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
          <div class="standards-row">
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
              
              <!-- 展开/收起按钮 + 全选/全不选 -->
              <div class="card-actions">
                <button 
                  class="toggle-items"
                  @click="toggleItems(index)"
                  :title="standard.showItems ? '收起' : '展开'"
                >
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="3" y1="6" x2="21" y2="6" stroke-linecap="round"/>
                    <line x1="3" y1="12" x2="21" y2="12" stroke-linecap="round" :opacity="standard.showItems ? 0 : 1" style="transition: opacity 0.3s ease"/>
                    <line x1="3" y1="18" x2="21" y2="18" stroke-linecap="round"/>
                  </svg>
                </button>

                <button
                  class="select-all-btn"
                  type="button"
                  :disabled="!standard?.items || standard.items.length === 0"
                  @click="toggleSelectAll(standard)"
                  :title="isAllSelected(standard) ? '全不选' : '全选'"
                >
                  {{ isAllSelected(standard) ? '全不选' : '全选' }}
                </button>
              </div>
              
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
            <!-- 新增：导出方式选择 -->
            <div class="form-group">
              <label>导出方式</label>
              <div class="export-mode-selection">
                <label class="mode-radio">
                  <input 
                    type="radio" 
                    v-model="exportMode"
                    value="selected"
                  >
                  导出选中字段（原有方式）
                </label>
                <label class="mode-radio">
                  <input 
                    type="radio" 
                    v-model="exportMode"
                    value="all"
                  >
                  导出所有字段（新方式）
                </label>
              </div>
            </div>
            <!-- 原有字段选择，只在选中字段模式下显示 -->
            <div class="form-group" v-if="exportMode === 'selected'">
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
            <!-- 新增：新导出方式说明 -->
            <div class="form-group" v-if="exportMode === 'all'">
              <div class="export-info">
                <p><strong>新导出方式说明：</strong></p>
                <p>• 将导出选中项目的所有字段</p>
                <p>• 每个文件单独导出，包含该文件下所有选中项目</p>
                <p>• 导出文件将包含完整的项目信息</p>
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
                  <th>标准编号</th>
                  <th>标准名称</th>
                  <th>项目编号</th>
                  <th>项目名称</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in selectedPreviewData" :key="`${item.fileId}-${item.projectNo}`">
                  <td>{{ item.standardNo }}</td>
                  <td>{{ item.standardName }}</td>
                  <td>{{ item.projectNo }}</td>
                  <td>{{ item.projectName }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
// 导入接口
import { getProjectList, exportSelectedProjects, exportExcel, deleteFile, uploadExcel, exportAllFieldsByFile } from '@/api/report';
// 导入Excel工具函数
import { transformLuckyToExcel, downloadFile } from '@/utils/excelHelper';

// 基础状态
const standards = ref([]);
const selectedProjects = ref([]);
const loading = ref(true);
const error = ref('');

// 导出相关状态
const exportModalVisible = ref(false);
const exportName = ref('报表导出_' + new Date().toLocaleDateString());
const allFields = ref([
  { label: '项目编号', value: '项目编号' },  // 修改：value改为中文
  { label: '项目名称', value: '项目名称' },
  { label: '项目要求', value: '项目要求' },
  { label: '使用设备', value: '使用设备' },
  { label: '项目方法', value: '项目方法' },
  { label: '标准编号', value: '标准编号' },
  { label: '标准名称', value: '标准名称' }
]);
const selectedFields = ref(['项目编号', '项目名称', '项目要求', '使用设备', '项目方法', '标准编号', '标准名称']);
// 新增：导出方式选择
const exportMode = ref('selected'); 

// Excel预览编辑相关状态
const previewModalVisible = ref(false);
const previewLoading = ref(false);
const previewData = ref({});
const previewingProject = ref(null);
const currentFileId = ref('');

// 新增：所选数据预览相关状态
const selectedPreviewVisible = ref(false);
const selectedPreviewData = ref([]);

const projectKey = (fileId, projectNo) => `${String(fileId ?? '')}__${String(projectNo ?? '')}`

const selectedProjectKeySet = computed(() => {
  const set = new Set()
  const list = Array.isArray(selectedProjects.value) ? selectedProjects.value : []
  list.forEach((p) => {
    if (!p) return
    if (p.fileId == null || p.projectNo == null) return
    set.add(projectKey(p.fileId, p.projectNo))
  })
  return set
})

const isAllSelected = (standard) => {
  const items = standard?.items
  if (!Array.isArray(items) || items.length === 0) return false
  const fileId = standard?.fileId
  if (fileId == null) return false
  return items.every((it) => selectedProjectKeySet.value.has(projectKey(fileId, it?.projectNo)))
}

const toggleSelectAll = (standard) => {
  const items = standard?.items
  if (!Array.isArray(items) || items.length === 0) return
  const fileId = standard?.fileId
  if (fileId == null) return

  const all = isAllSelected(standard)
  const keysInStandard = new Set(items.map((it) => projectKey(fileId, it?.projectNo)))
  const current = Array.isArray(selectedProjects.value) ? selectedProjects.value : []

  if (all) {
    // 全不选：移除该标准下的所有项目
    selectedProjects.value = current.filter((p) => !keysInStandard.has(projectKey(p?.fileId, p?.projectNo)))
    return
  }

  // 全选：补齐缺失的项目（避免重复）
  const next = [...current]
  const seen = new Set(selectedProjectKeySet.value)
  items.forEach((it) => {
    const projectNo = it?.projectNo
    if (projectNo == null) return
    const k = projectKey(fileId, projectNo)
    if (!seen.has(k)) {
      next.push({ fileId, projectNo })
      seen.add(k)
    }
  })
  selectedProjects.value = next
}

// ---------------- 核心业务逻辑 ----------------
// 获取项目数据
const fetchProjects = async () => {
  try {
    loading.value = true;
    error.value = ''; // 清空之前的错误信息
    const res = await getProjectList();
    
    if (res.code === 200) {
      // 增强数据验证
      if (!res.data || !Array.isArray(res.data)) {
        error.value = '服务器返回数据格式异常';
        standards.value = [];
        return;
      }
      
      if (res.data.length === 0) {
        error.value = '暂无报表数据';
        standards.value = [];
        return;
      }
      
      standards.value = groupProjectByFileId(res.data);
      standards.value.forEach(item => {
        item.showItems = false;
        item.isExpanded = false;
      });
    } else {
      error.value = res.message || '获取数据失败';
      standards.value = [];
    }
  } catch (err) {
    error.value = '网络错误，无法获取数据';
    standards.value = [];
    console.error('获取项目数据失败：', err);
  } finally {
    loading.value = false;
  }
};


// 确认导出
const confirmExport = async () => {
  if (selectedProjects.value.length === 0) {
    alert('请至少选择一个项目');
    return;
  }

  try {
    if (exportMode.value === 'selected') {
      // 原有导出方式：导出选中字段
      const exportData = [];
      selectedProjects.value.forEach(project => {
        selectedFields.value.forEach(field => {
          exportData.push({
            fileId: project.fileId,
            projectNo: project.projectNo,
            fieldName:
 field
          });
        });
      });
      const blob = await exportSelectedProjects(exportData);
      downloadFile(blob, exportName.value);
    } else {
      // 新导出方式：按文件分组，每个文件单独导出所有字段
      
      // 按fileId分组项目编号
      const fileGroups = {};
      selectedProjects.value.forEach(project => {
        if (!fileGroups[project.fileId]) {
          fileGroups[project.fileId] = [];
        }
        fileGroups[project.fileId].push(project.projectNo);
      });
      
      // 为每个文件单独导出
      for (const [fileId, projectNos] of Object.entries(fileGroups)) {
        const blob = await exportAllFieldsByFile(fileId, projectNos);
        // 获取文件名
        const standard = standards.value.find(s => s.fileId === fileId);
        const fileName =
 standard 
          ? `${standard.standard_no}_${exportName.value}`
          : exportName.value;
        downloadFile(blob, fileName);
      }
    }
    
    closeExportModal();
    selectedProjects.value = [];
  } catch (err) {
    const errMsg = err.response?.data?.message || err.message || '未知错误';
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
          equipment: project.equipment || '',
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
      // 清除已选项目中的旧fileId，因为编辑后fileId会变化
      const oldFileId = currentFileId.value;
      if (oldFileId) {
        selectedProjects.value = selectedProjects.value.filter(
          p => p.fileId !== oldFileId
        );
      }
      // 刷新报表数据，重新获取所有fileId和信息
      await fetchProjects();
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

// ---------------- 卡片展开逻辑 ----------------
const toggleItems = (index) => {
  standards.value[index].showItems = !standards.value[index].showItems;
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
  // 增强数据验证
  if (!Array.isArray(data)) {
    console.warn('groupProjectByFileId: 输入数据不是数组');
    return [];
  }
  
  const groupMap = {};
  data.forEach(item => {
    // 验证必要字段
    if (!item || !item.fileId) {
      console.warn('groupProjectByFileId: 跳过无效数据项', item);
      return;
    }
    
    if (!groupMap[item.fileId]) {
      groupMap[item.fileId] = {
        fileId: item.fileId,
        standard_no: item.standardNo || '未知标准',
        standard_name: item.standardName || '未知名称',
        import_time: item.importTime || '',
        items: [],
        showItems: false
      };
    }
    
    // 验证项目数据
    if (item.projectNo) {
      groupMap[item.fileId].items.push({
        projectNo: item.projectNo,
        projectName: item.projectName || '未知项目',
        projectRequirement: item.projectRequirement || '',
        equipment: item.equipment || '',
        projectMethod: item.projectMethod || ''
      });
    }
  });
  
  const result = Object.values(groupMap);
  console.log('分组后的标准数量:', result.length);
  return result;
};

// ---------------- 初始化 ----------------
onMounted(() => {
  fetchProjects();
});
</script>

<style scoped>
/* 基础容器样式 */
.report-center {
  width: 100%;
  margin: 0;
  font-family: var(--font-family-base, 'Segoe UI', 'Microsoft YaHei', sans-serif);
  position: relative;
  min-height: 400px;
  display: flex;
  flex-direction: column;
  gap: 16px;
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
  width: 100%;
  margin: 0 0 24px 0;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

/* 新增：预览所选数据按钮样式 */
.preview-selected-btn {
  background: var(--md-sys-color-primary, #1a73e8);
  color: var(--md-sys-color-on-primary, #fff);
  border: none;
  height: 40px;
  padding: 0 24px;
  border-radius: var(--shape-corner-full, 9999px);
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.2s ease, box-shadow 0.2s ease;
  font-weight: 500;
  box-shadow: none;
}

.preview-selected-btn.disabled,
.preview-selected-btn:disabled {
  background: #d0d0d0;
  cursor: not-allowed;
  box-shadow: none;
  color: #999999;
}

.preview-selected-btn:hover:not(:disabled) {
  background: var(--md-sys-color-primary-hover, #1765cc);
  box-shadow: var(--elevation-1, 0 1px 2px rgba(0,0,0,0.3));
}

.export-btn {
  background: var(--md-sys-color-primary, #1a73e8);
  color: var(--md-sys-color-on-primary, #fff);
  border: none;
  height: 40px;
  padding: 0 24px;
  border-radius: var(--shape-corner-full, 9999px);
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.2s ease, box-shadow 0.2s ease;
  font-weight: 500;
  box-shadow: none;
}

.export-btn.disabled, .export-btn:disabled {
  background: #d0d0d0;
  cursor: not-allowed;
  box-shadow: none;
  color: #999999;
}

.export-btn:hover:not(:disabled) {
  background: var(--md-sys-color-primary-hover, #1765cc);
  box-shadow: var(--elevation-1, 0 1px 2px rgba(0,0,0,0.3));
}

/* 卡片滚动容器 */
.standards-container {
  position: relative;
  width: 100%;
}

.standards-scroll-wrapper {
  position: relative;
  width: 100%;
}

.standards-scroll {
  overflow: visible;
}

.standards-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: flex-start;
}

/* 标准卡片样式 */
.standard-card {
  width: calc(33.333% - 12px);
  min-width: 280px;
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.2s ease;
}

.standard-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.standard-info {
  margin-bottom: 12px;
}

.standard-no {
  font-weight: 600;
  color: var(--md-sys-color-primary, #0b57d0);
  font-size: 13px;
  margin-bottom: 6px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.standard-name {
  color: #333333;
  font-size: 13px;
  margin-bottom: 8px;
  line-height: 1.5;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  font-weight: 500;
}

/* 展开/收起按钮 */
.card-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
}

.toggle-items {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  padding: 0;
  border: 1px solid #e8e8e8;
  background: #f9f9f9;
  border-radius: 6px;
  cursor: pointer;
  color: #666666;
  transition: all 0.2s ease;
}

.toggle-items:hover {
  background: #f0f0f0;
  border-color: var(--md-sys-color-primary, #0b57d0);
  color: var(--md-sys-color-primary, #0b57d0);
  transform: scale(1.05);
}

.toggle-items svg {
  width: 16px;
  height: 16px;
}

.select-all-btn {
  height: 28px;
  padding: 0 10px;
  border: 1px solid #e8e8e8;
  background: #f9f9f9;
  border-radius: 6px;
  cursor: pointer;
  color: #666666;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.select-all-btn:hover:not(:disabled) {
  background: #f0f0f0;
  border-color: var(--md-sys-color-primary, #0b57d0);
  color: var(--md-sys-color-primary, #0b57d0);
}

.select-all-btn:disabled {
  background: #f5f5f5;
  color: #999999;
  cursor: not-allowed;
}

/* 预览编辑按钮样式 */
.preview-btn {
  margin-left: 6px;
  padding: 0 12px;
  font-size: 11px;
  background: var(--md-sys-color-secondary-container, #dbe2f9);
  color: var(--md-sys-color-on-secondary-container, #0d1d39);
  border: none;
  border-radius: var(--shape-corner-full, 9999px);
  cursor: pointer;
  height: 20px;
  line-height: 1;
  font-weight: 500;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.preview-btn:hover {
  background: #ced6ed;
  box-shadow: none;
}

.project-item input[type="checkbox"] {
  margin-right: 8px;
  width: 14px;
  height: 14px;
  cursor: pointer;
}

.project-no {
  color: var(--md-sys-color-primary, #0b57d0);
  font-weight: 500;
  min-width: 60px;
  font-size: 13px;
}

.project-name {
  color: #666666;
  flex: 1;
  font-size: 13px;
}

/* 项目列表样式 */
.project-list {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.project-list-inner {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.project-item {
  display: flex;
  align-items: center;
  padding: 6px 8px;
  border-radius: 4px;
}

.project-item:hover {
  background: #f5f5f5;
}

.project-item label {
  display: flex;
  align-items: center;
  flex: 1;
  gap: 6px;
  cursor: pointer;
  margin: 0;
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
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.12);
  overflow: hidden;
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

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  color: #fff;
  font-weight: 600;
  letter-spacing: 0.2px;
}

.preview-subtitle {
  font-weight: normal;
  margin-left: 10px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
}

.close-btn {
  color: #fff;
  background: rgba(255,255,255,0.12);
  border: 1px solid rgba(255,255,255,0.18);
  border-radius: 8px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 16px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.close-btn:hover {
  background: rgba(255,255,255,0.2);
}

.modal-body {
  padding: 20px;
}

/* 新增：预览表格样式 */
.preview-table-container {
  max-height: min(60vh, 520px);
  overflow-y: auto;
  overflow-x: hidden;
  -webkit-overflow-scrolling: touch;
  border-radius: 8px;
  border: 1px solid #e0e2e5;
}

.preview-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.preview-table th,
.preview-table td {
  padding: 14px 16px;
  text-align: left;
}

.preview-table th {
  background-color: var(--md-sys-color-surface-container, #f0f4f9);
  color: #444746;
  font-weight: 500;
  font-size: 14px;
  border-bottom: 1px solid #e0e2e5;
}

.preview-table td {
  color: #1f1f1f;
  border-bottom: 1px solid #f0f0f0;
}

.preview-table tr:last-child td {
  border-bottom: none;
}

.preview-table tr:hover {
  background-color: #f8f9fa;
}

/* Excel编辑模态框样式 */
.modal-excel {
  width: min(1200px, 95vw);
  height: 90vh;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
}

.excel-body {
  padding: 0 !important;
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0; /* 允许内部 flex 子项收缩，避免把弹窗撑出屏幕 */
  overflow: hidden; /* 让滚动交给 Luckysheet 内部 */
  position: relative;
}

.excel-editor {
  flex: 1;
  min-height: 0;
  width: 100%;
  height: 100%;
  position: relative;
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
  font-size: 13px;
  color: #333333;
  font-weight: 500;
  letter-spacing: 0.2px;
}

.export-form input[type="text"] {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #dcdfe1;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
  background: #f9f9f9;
  color: #333333;
  transition: all 0.2s ease;
}

.export-form input[type="text"]:focus {
  outline: none;
  border-color: var(--md-sys-color-primary, #0b57d0);
  background: #fff;
  box-shadow: 0 0 0 2px rgba(11, 87, 208, 0.1);
}

.fields-selection {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 8px 0;
}

.field-checkbox {
  display: flex;
  align-items: center;
  font-size: 13px;
  color: #333333;
  cursor: pointer;
}

.field-checkbox input[type="checkbox"] {
  margin-right: 6px;
  width: 14px;
  height: 14px;
  cursor: pointer;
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
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  border: none;
  font-weight: 500;
  transition: all 0.2s ease;
}

.btn.cancel {
  background: #f5f5f5;
  color: #666666;
}

.btn.cancel:hover {
  background: #efefef;
  color: #333333;
}

.btn.export {
  background: var(--md-sys-color-primary, #0b57d0);
  color: #fff;
}

.btn.export:disabled {
  background: #d0d0d0;
  cursor: not-allowed;
  color: #999999;
}

.btn.export:hover:not(:disabled) {
  background: #0a4fb8;
  box-shadow: 0 2px 8px rgba(11, 87, 208, 0.3);
}

/* 响应式适配 */
@media (max-width: 768px) {
  .top-action-bar {
    width: 100%;
    flex-direction: column;
    gap: 10px;
    align-items: flex-end;
  }
  .preview-selected-btn {
    margin-right: 0;
  }
  .modal-excel {
    width: 96vw;
    height: 92vh;
    max-height: 92vh;
  }
}
/* 新增样式 */
.export-mode-selection {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.mode-radio {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.mode-radio input[type="radio"] {
  margin: 0;
}

.export-info {
  background-color: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: 4px;
  padding: 12px;
  font-size: 14px;
}

.export-info p {
  margin: 4px 0;
}

.export-info strong {
  color: #0369a1;
}
</style>