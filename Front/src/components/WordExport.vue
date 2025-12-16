<template>
  <div class="word-export-container">
    <div class="export-header">
      <h3 class="page-title">Word文档导出</h3>
      <p class="export-desc">输入标准编号，查询并选择要导出的内容，生成所需的Word文档</p>
    </div>

    <div class="export-options">
      <!-- 标准编号输入 -->
      <div class="form-group">
        <label class="form-label">标准编号 <span class="required">*</span></label>
        <div class="input-group">
          <input 
            v-model="standardNo" 
            type="text" 
            class="form-input" 
            placeholder="例如：GB 15810-2019"
          />
          <button 
            class="btn primary query-btn" 
            @click="queryStandard"
            :disabled="isQuerying || !standardNo.trim()"
          >
            <span v-if="isQuerying">查询中...</span>
            <span v-else>查询</span>
          </button>
        </div>
      </div>

      <!-- 查询结果展示 -->
      <div v-if="standardInfo && Object.keys(standardInfo).length > 0" class="query-result">
        <div class="result-header">
          <h4>查询结果</h4>
          <div class="result-info">
            <span class="standard-name">{{ standardInfo.standard_name || '未获取到标准名称' }}</span>
          </div>
        </div>
        
        <!-- 展示文档结构信息 -->
        <div class="document-structure" v-if="documentStructure.length > 0">
          <h5>文档结构</h5>
          <ul class="structure-list">
            <li v-for="item in documentStructure" :key="item.id">
              {{ item.name }} ({{ item.count }} 项)
            </li>
          </ul>
        </div>
        
<!-- 字段详情展示和勾选 -->
<div v-if="fieldDetails.length > 0" class="field-details">
  <h5>可选择表和字段</h5>
  <div class="field-groups">
    <div 
      v-for="group in fieldDetails" 
      :key="group.id" 
      class="field-group"
    >
      <div class="field-group-header">
        <label class="checkbox-item group-checkbox">
          <input 
            type="checkbox" 
            :checked="isGroupSelected(group.id)"
            @change="toggleGroupSelection(group.id)"
          />
          <span class="group-name">{{ group.name }}</span>
          <span class="field-count">({{ group.fields.length }} 个字段)</span>
        </label>
      </div>
      <div class="field-list">
        <label 
          v-for="field in group.fields" 
          :key="field.id" 
          class="checkbox-item field-checkbox"
        >
          <input 
            type="checkbox" 
            v-model="selectedFields" 
            :value="`${group.id}.${field.id}`"
          />
          <span>{{ field.name }}</span>
        </label>
      </div>
    </div>
  </div>
</div>
      </div>

      <!-- 导出类型选择 -->
      <div class="form-group">
        <label class="form-label">导出类型 <span class="required">*</span></label>
        <select v-model="exportType" class="form-select">
          <option value="standard">标准文档（完整内容）</option>
          <option value="custom">自定义文档（选择性导出）</option>
        </select>
      </div>

      <!-- 自定义内容选项 -->
      <div v-if="exportType === 'custom' && availableContents.length > 0" class="custom-options">
        <div class="form-group">
          <label class="form-label">选择要导出的内容类型：</label>
          <div class="checkbox-group">
            <label class="checkbox-item" v-for="content in availableContents" :key="content.id">
              <input 
                type="checkbox" 
                v-model="selectedContents" 
                :value="content.id"
              />
              <span>{{ content.name }}</span>
            </label>
          </div>
        </div>
        
        <div class="form-group">
          <label class="form-label">文档标题</label>
          <input 
            v-model="customTitle" 
            type="text" 
            class="form-input" 
            :placeholder="`${standardInfo.standard_name || '标准'} - 自定义导出`"
          />
        </div>
      </div>

      <!-- 导出按钮组 -->
      <div class="btn-group">
        <button 
          class="btn primary export-btn" 
          @click="handleExport"
          :disabled="isExporting || !standardNo.trim() || (exportType === 'custom' && selectedContents.length === 0)"
        >
          <span v-if="isExporting">导出中...</span>
          <span v-else>开始导出</span>
        </button>
        <button 
          class="btn secondary reset-btn" 
          @click="resetForm"
        >
          重置
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import request from '@/utils/request'; // 导入请求工具

// 英文字段名到中文字段名的映射表
const fieldNameMap = {
  // 通用字段
  'id': 'ID',
  'file_id': '文件ID',
  'create_time': '创建时间',
  'update_time': '更新时间',
  
  // 标准基本信息 (excel_standard_info)
  'standard_no': '标准编号',
  'standard_name': '标准名称',
  'english_name': '英文名称',
  'iso_standard_ref': 'ISO标准引用',
  'publish_date': '发布日期',
  'implement_date': '实施日期',
  
  // 检验要求 (excel_inspection_requirement)
  'project_no': '项目编号',
  'project_name': '项目名称',
  'project_requirement': '项目要求',
  'clause_type': '条款类型',
  'parent_project_no': '父项目编号',
  'sort_order': '排序顺序',
  
  // 附录内容 (excel_appendix)
  'appendix_code': '附录代码',
  'appendix_name': '附录名称',
  'appendix_title': '附录标题',
  'appendix_content': '附录内容',
  'appendix_type': '附录类型',
  
  // 前言和引言 (excel_foreword)
  'foreword_content': '前言内容',
  'introduction': '引言',
  'scope_content': '适用范围',
  'normative_references': '规范性引用文件',
  'naming_content': '命名内容',
  
  // 其他要求 (excel_other_requirement)
  'requirement_type': '要求类型',
  
  // 术语定义 (excel_term_definition)
  'term_no': '术语编号',
  'term_name': '术语名称',
  'definition': '定义',
  
  // 文件记录 (excel_file_record)
  'original_file_name': '原始文件名',
  'stored_file_name': '存储文件名',
  'file_path': '文件路径',
  'file_size': '文件大小',
  'file_type': '文件类型',
  'uploader_id': '上传者ID',
  'status': '状态',
  'remark': '备注',
  'upload_time': '上传时间'
};

// 字段名翻译函数
const translateFieldName = (englishName) => {
  // 如果映射表中有对应的中文名称，则返回中文名称，否则返回英文名称
  return fieldNameMap[englishName] || englishName;
};

// 标准编号
const standardNo = ref('');

// 标准信息
const standardInfo = ref({});

// 文档结构信息
const documentStructure = ref([]);

// 导出类型
const exportType = ref('standard');

// 可用的导出内容类型
const availableContents = ref([]);

// 选中的导出内容类型
const selectedContents = ref([]);

// 字段详情信息 - 新增
const fieldDetails = ref([]);

// 选中的具体字段 - 新增
const selectedFields = ref([]);

// 自定义标题
const customTitle = ref('');

// 加载状态
const isQuerying = ref(false);
const isExporting = ref(false);

// 判断整个组是否被选中 - 新增
const isGroupSelected = (groupId) => {
  const group = fieldDetails.value.find(g => g.id === groupId);
  if (!group || !group.fields || group.fields.length === 0) return false;
  return group.fields.every(field => 
    selectedFields.value.includes(`${groupId}.${field.id}`)
  );
};

// 切换整个组的选择状态 - 新增
const toggleGroupSelection = (groupId) => {
  const group = fieldDetails.value.find(g => g.id === groupId);
  if (!group || !group.fields || group.fields.length === 0) return;
  
  const groupFields = group.fields.map(field => `${groupId}.${field.id}`);
  const isAllSelected = isGroupSelected(groupId);
  
  console.log(`切换组选择状态: ${groupId}, 当前状态: ${isAllSelected ? '已全选' : '未全选'}`);
  
  if (isAllSelected) {
    // 取消选择该组所有字段
    selectedFields.value = selectedFields.value.filter(
      field => !groupFields.includes(field)
    );
    console.log(`取消选择组 ${groupId} 的字段`);
  } else {
    // 选择该组所有字段
    const newFields = [...selectedFields.value];
    groupFields.forEach(field => {
      if (!newFields.includes(field)) {
        newFields.push(field);
      }
    });
    selectedFields.value = newFields; // 使用新数组确保响应式更新
    console.log(`选择组 ${groupId} 的所有字段`);
  }
  
  console.log('当前选中的字段:', selectedFields.value);
};

// 验证标准编号格式
const validateStandardNo = (no) => {
  // 标准编号通常遵循特定格式，如 GB/T 12345-2020 或 YY/T 1234-2020
  const regex = /^[A-Z]{1,3}(\/[A-Z])?\s+\d{4,5}(-\d{4})?$/i;
  return regex.test(no.trim());
};

// 查询标准信息
const queryStandard = async () => {
  // 参数验证
  if (!standardNo.value.trim()) {
    alert('请输入标准编号');
    return;
  }
  
  // 标准编号格式验证
  if (!validateStandardNo(standardNo.value)) {
    alert('标准编号格式不正确，请按照类似 "GB/T 12345-2020" 的格式输入');
    return;
  }
  
  isQuerying.value = true;
  
  try {
    // 调用后端接口查询标准信息和可导出内容
    const response = await request.get('/api/get_word_list', {
      params: { standard_no: standardNo.value.trim() }
    });
    console.log('get_word_list接口返回结果:', response);

    
    if (response.code === 200) {
      const data = response.data;
      
      // 设置标准信息
      standardInfo.value = {
        standard_no: data.standard_no,
        standard_name: data.excel_standard_info && data.excel_standard_info.length > 0 ? 
          data.excel_standard_info[1] : '未获取到标准名称'
      };
      
      // 解析返回的数据结构，生成可导出内容类型
      availableContents.value = [
        { id: 'standard_info', name: '标准基本信息' },
        { id: 'inspection_requirement', name: '检验要求' },
        { id: 'appendix', name: '附录内容' },
        { id: 'foreword', name: '前言和引言' },
        { id: 'other_requirement', name: '其他要求' },
        { id: 'term_definition', name: '术语定义' }
      ];
      
      // 构建文档结构信息用于展示
      documentStructure.value = [
        {
          id: 'standard_info',
          name: '标准信息',
          count: data.excel_standard_info ? data.excel_standard_info.length - 1 : 0
        },
        {
          id: 'inspection_requirement',
          name: '检验要求',
          count: data.excel_inspection_requirement ? data.excel_inspection_requirement.length - 1 : 0
        },
        {
          id: 'appendix',
          name: '附录内容',
          count: data.excel_appendix ? data.excel_appendix.length - 1 : 0
        },
        {
          id: 'foreword',
          name: '前言和引言',
          count: data.excel_foreword ? data.excel_foreword.length - 1 : 0
        },
        {
          id: 'other_requirement',
          name: '其他要求',
          count: data.excel_other_requirement ? data.excel_other_requirement.length - 1 : 0
        },
        {
          id: 'term_definition',
          name: '术语定义',
          count: data.excel_term_definition ? data.excel_term_definition.length - 1 : 0
        }
      ].filter(item => item.count > 0);
      
      // 解析具体字段信息 - 新增
      fieldDetails.value = [];
      
      // 处理标准基本信息字段
      if (data.excel_standard_info && data.excel_standard_info.length > 0) {
        const standardFields = [];
        // 直接使用数组作为表头，不再获取第一个元素
        const headers = data.excel_standard_info;
        
        console.log('标准基本信息表头:', headers);
        
        // 创建字段信息
        headers.forEach((header, index) => {
          if (typeof header === 'string' && header.trim()) {
            standardFields.push({
              id: header, // 使用实际字段名作为ID
              name: translateFieldName(header),
              description: `标准信息字段 ${index + 1}`
            });
          }
        });
        
        fieldDetails.value.push({
          id: 'standard_info',
          name: '标准基本信息',
          fields: standardFields
        });
      }
      
      // 处理检验要求字段
      if (data.excel_inspection_requirement && data.excel_inspection_requirement.length > 0) {
        const inspectionFields = [];
        // 直接使用数组作为表头
        const headers = data.excel_inspection_requirement;
        
        console.log('检验要求表头:', headers);
        
        headers.forEach((header, index) => {
          if (typeof header === 'string' && header.trim()) {
            inspectionFields.push({
              id: header, // 使用实际字段名作为ID
              name: translateFieldName(header),
              description: `检验要求字段 ${index + 1}`
            });
          }
        });
        
        fieldDetails.value.push({
          id: 'inspection_requirement',
          name: '检验要求',
          fields: inspectionFields
        });
      }
      
      // 处理其他类型的字段
      const fieldTypes = [
        { key: 'excel_appendix', name: '附录内容', id: 'appendix' },
        { key: 'excel_foreword', name: '前言和引言', id: 'foreword' },
        { key: 'excel_other_requirement', name: '其他要求', id: 'other_requirement' },
        { key: 'excel_term_definition', name: '术语定义', id: 'term_definition' }
      ];
      
      fieldTypes.forEach(fieldType => {
        if (data[fieldType.key] && data[fieldType.key].length > 0) {
          const fields = [];
          // 直接使用数组作为表头
          const headers = data[fieldType.key];
          
          console.log(`${fieldType.name}表头:`, headers);
          
          headers.forEach((header, index) => {
            if (typeof header === 'string' && header.trim()) {
              fields.push({
                id: header, // 使用实际字段名作为ID
                name: translateFieldName(header),
                description: `${fieldType.name}字段 ${index + 1}`
              });
            }
          });
          
          fieldDetails.value.push({
            id: fieldType.id,
            name: fieldType.name,
            fields: fields
          });
        }
      });
      
      // 默认选中所有可用内容类型
      selectedContents.value = availableContents.value.map(item => item.id);
      
      // 修复：正确设置默认选中所有字段 - 使用响应式方式
      const allFieldIds = [];
      fieldDetails.value.forEach(group => {
        if (group.fields && group.fields.length > 0) {
          group.fields.forEach(field => {
            allFieldIds.push(`${group.id}.${field.id}`);
          });
        }
      });
      
      console.log('所有字段ID:', allFieldIds);
      selectedFields.value = [...allFieldIds]; // 使用新数组确保响应式更新
      
      // 设置默认自定义标题
      customTitle.value = `${standardInfo.value.standard_name || standardNo.value} - 自定义导出`;
      
      console.log('查询成功，获取到数据:', data);
      console.log('解析后的字段详情:', fieldDetails.value);
      console.log('默认选中的字段:', selectedFields.value); // 添加调试信息
    } else {
      alert(`查询失败：${response.message || '未知错误'}`);
      resetForm();
    }
  } catch (error) {
    console.error('查询标准信息失败:', error);
    alert('查询失败，请检查网络连接或后端服务是否正常');
    resetForm();
  } finally {
    isQuerying.value = false;
  }
};

// 处理导出
const handleExport = async () => {
  // 表单验证
  if (!standardNo.value.trim()) {
    alert('请输入标准编号');
    return;
  }
  
  // 标准编号格式验证
  if (!validateStandardNo(standardNo.value)) {
    alert('标准编号格式不正确，请按照类似 "GB/T 12345-2020" 的格式输入');
    return;
  }
  
  // 导出类型验证
  if (exportType.value !== 'standard' && exportType.value !== 'custom') {
    alert('导出类型无效');
    return;
  }
  
  // 自定义导出时需要选择内容
  if (exportType.value === 'custom') {
    if (selectedContents.value.length === 0) {
      alert('请至少选择一项要导出的内容');
      return;
    }
    
    // 如果选择了自定义导出但没有选择任何字段，则给出警告
    if (selectedFields.value.length === 0) {
      const confirmed = confirm('您没有选择任何字段，将导出所选内容类型的全部字段。是否继续？');
      if (!confirmed) {
        return;
      }
    }
  }
  
  isExporting.value = true;
  
  try {
    // 构建导出参数 - 按表名分组字段
    // 分组ID到实际表名的映射
    const groupToTableNameMap = {
      'standard_info': 'excel_standard_info',
      'inspection_requirement': 'excel_inspection_requirement',
      'appendix': 'excel_appendix',
      'foreword': 'excel_foreword',
      'other_requirement': 'excel_other_requirement',
      'term_definition': 'excel_term_definition'
    };
    
    // 按表名分组选中的字段
    const selectedFieldsByTable = {};
    selectedFields.value.forEach(fieldStr => {
      // 从"组ID.字段名"格式中提取组ID和字段名部分
      const [groupId, fieldName] = fieldStr.split('.');
      const tableName = groupToTableNameMap[groupId];
      
      if (tableName) {
        if (!selectedFieldsByTable[tableName]) {
          selectedFieldsByTable[tableName] = [];
        }
        selectedFieldsByTable[tableName].push(fieldName);
      }
    });
    
    // 对于未选择任何字段的表，默认导出所有字段
    selectedContents.value.forEach(contentId => {
      const tableName = groupToTableNameMap[contentId];
      if (tableName && !selectedFieldsByTable[tableName]) {
        // 如果该表没有选择任何字段，将其标记为导出所有字段（空数组表示所有字段）
        selectedFieldsByTable[tableName] = [];
      }
    });
    
    const exportParams = {
      standard_no: standardNo.value.trim(),
      export_type: exportType.value,
      file_format: 'docx',
      custom_title: exportType.value === 'custom' ? customTitle.value : '',
      selected_contents: selectedContents.value, // 始终传递选中的内容类型
      selected_fields: selectedFieldsByTable // 按表名分组的字段列表
    };
    
    console.log('导出参数:', exportParams);
    console.log('=== Word导出参数调试信息 ===');
    console.log('标准编号:', exportParams.standard_no);
    console.log('导出类型:', exportParams.export_type);
    console.log('文件格式:', exportParams.file_format);
    console.log('自定义标题:', exportParams.custom_title);
    console.log('选中的内容类型:', exportParams.selected_contents);
    console.log('选中的字段:', exportParams.selected_fields);
    console.log('按表名分组的字段统计:');
    Object.entries(exportParams.selected_fields).forEach(([tableName, fields]) => {
      console.log(`  ${tableName}: ${fields.length > 0 ? fields.join(', ') : '所有字段'}`);
    });
    console.log('完整导出参数:', JSON.stringify(exportParams, null, 2));
    console.log('========================');
    
    // 调用后端导出接口，使用blob响应类型
    // 修正API路径为后端实际提供的路径 /api/export_word
    const response = await request.post('/api/export_word', exportParams, {
      responseType: 'blob',
      headers: {
        'Content-Type': 'application/json'
      }
    });
    
    // 处理二进制响应，创建下载链接
    // 检查响应类型是否为Blob
    if (!(response instanceof Blob)) {
      throw new Error('响应不是有效的Blob对象');
    }
    
    // 获取文件名
    let fileName = `${standardNo.value}_${exportType.value === 'standard' ? '标准文档' : '自定义文档'}_${new Date().getTime()}.docx`;
    
    // 尝试从Content-Disposition头获取文件名
    const contentDisposition = response.headers ? response.headers['content-disposition'] : null;
    if (contentDisposition) {
      const filenameMatch = contentDisposition.match(/filename="?([^"]+)"?/);
      if (filenameMatch && filenameMatch[1]) {
        fileName = decodeURIComponent(filenameMatch[1]);
      }
    }
    
    // 创建Blob对象
    const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document' });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    
    link.href = url;
    link.setAttribute('download', fileName);
    document.body.appendChild(link);
    link.click();
    
    // 清理
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);
    
    console.log('导出成功，文件已开始下载');
  } catch (error) {
    console.error('导出失败:', error);
    
    // 错误处理增强
    let errorMessage = '导出失败，请检查网络连接或后端服务是否正常';
    
    // 如果是响应错误，尝试获取服务器返回的错误信息
    if (error.response && error.response.data) {
      try {
        // 尝试解析错误响应中的JSON消息
        const reader = new FileReader();
        reader.onload = () => {
          try {
            const errorData = JSON.parse(reader.result);
            alert(`导出失败：${errorData.message || errorMessage}`);
          } catch (parseError) {
            alert(errorMessage);
          }
        };
        reader.onerror = () => {
          alert(errorMessage);
        };
        reader.readAsText(error.response.data);
        return;
      } catch (e) {
        // 如果无法解析错误信息，则使用默认消息
      }
    }
    
    alert(errorMessage);
  } finally {
    isExporting.value = false;
  }
};

// 重置表单
const resetForm = () => {
  standardNo.value = '';
  standardInfo.value = {};
  documentStructure.value = [];
  exportType.value = 'standard';
  availableContents.value = [];
  selectedContents.value = [];
  fieldDetails.value = []; // 重置字段详情
  selectedFields.value = []; // 重置选中字段
  customTitle.value = '';
};
</script>

<style scoped>
.word-export-container {
  background: var(--md-sys-color-surface);
  border-radius: var(--shape-corner-large);
  border: 1px solid #e0e2e5;
  padding: 24px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
  font-family: var(--font-family-base);
  color: #1f1f1f;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.export-header h3 {
  font-size: 24px;
  font-weight: 400;
  color: #1f1f1f;
  margin-bottom: 24px;
  border-bottom: none;
  padding-bottom: 0;
}

.export-desc {
  margin: 0;
  color: #666666;
  font-size: 13px;
  line-height: 1.5;
}

.export-options {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.page-title {
  font-size: 24px;
  font-weight: 400;
  color: #1f1f1f;
  margin-bottom: 24px;
  border-bottom: none;
  padding-bottom: 0;
}
.form-label {
  display: flex;
  align-items: center;
  gap: 4px;
  font-weight: 500;
  color: #333333;
  font-size: 13px;
  margin: 0;
  letter-spacing: 0.2px;
}

.required {
  color: #d93025;
}

.form-input,
.form-select {
  width: 100%;
  height: 48px;
  padding: 0 20px;
  border: none;
  border-radius: var(--shape-corner-full);
  font-size: 15px;
  background: var(--md-sys-color-surface-container);
  color: #1f1f1f;
  box-sizing: border-box;
  transition: all 0.2s ease;
  font-family: var(--font-family-base);
}

.form-input::placeholder {
  color: #9aa0a6;
}

.form-input:focus,
.form-select:focus {
  outline: none;
  background: var(--md-sys-color-surface);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.input-group {
  display: flex;
  gap: 12px;
}

.input-group .form-input {
  flex: 1;
}

.query-btn {
  height: 48px;
  padding: 0 32px;
  border-radius: var(--shape-corner-full);
  white-space: nowrap;
  background-color: var(--md-sys-color-primary);
  color: var(--md-sys-color-on-primary);
  border: none;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.query-btn:hover:not(:disabled) {
  background-color: #0b4db5;
  box-shadow: var(--elevation-1);
  transform: translateY(-1px);
}

.query-btn:disabled {
  background-color: rgba(31, 31, 31, 0.12);
  color: rgba(31, 31, 31, 0.38);
  box-shadow: none;
  cursor: not-allowed;
}

.query-result,
.custom-options,
.field-details {
  background: #f9f9f9;
  border: 1px solid #e8e8e8;
  border-radius: var(--shape-corner-medium, 8px);
  padding: 12px;
  box-shadow: none;
}

.result-header h4,
.field-details h5,
.document-structure h5 {
  margin: 0 0 8px;
  font-size: 13px;
  font-weight: 500;
  color: #333333;
  letter-spacing: 0.2px;
}

.standard-name {
  font-weight: 600;
  color: var(--md-sys-color-primary, #0b57d0);
}

.document-structure {
  margin: 4px 0 8px;
}

.structure-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 4px;
}

.structure-list li {
  font-size: 13px;
  color: #5f6368;
}

.field-groups {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.field-group {
  border: 1px solid #e4e7ed;
  border-radius: var(--shape-corner-small, 8px);
  overflow: hidden;
  background: #fff;
}

.field-group-header {
  background: #f5f7fa;
  padding: 10px 14px;
  border-bottom: 1px solid #ebeef5;
}

.group-checkbox,
.group-name {
  font-weight: 600;
  color: #303133;
}

.field-list {
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-height: 240px;
  overflow-y: auto;
}

.field-checkbox {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 13px;
  color: #3c4043;
}

.field-checkbox input {
  margin-top: 2px;
}

.btn-group {
  display: flex;
  gap: 12px;
  margin-top: 12px;
}

.btn.secondary {
  background-color: #fff;
  color: var(--md-sys-color-primary, #0b57d0);
  border: 1px solid #dcdfe1;
  border-radius: 6px;
  height: 40px;
  font-weight: 500;
  font-size: 14px;
}

.btn.secondary:hover:not(:disabled) {
  background-color: #f5f5f5;
  border-color: var(--md-sys-color-primary, #0b57d0);
  color: var(--md-sys-color-primary, #0b57d0);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}
</style>
