<template>
  <div class="tech-requirement-editor">
    <div class="editor-header">
      <h2>医疗器械产品技术要求编辑器</h2>
      <p>根据国家标准编制产品技术要求</p>
    </div>

    <div class="editor-container">
      <!-- 产品信息 -->
      <div class="section-card">
        <div class="section-header">
          <h3><i class="el-icon-info"></i> 产品基本信息</h3>
        </div>
        <div class="section-content">
          <div class="form-group">
            <label class="form-label">医疗器械产品技术要求编号：</label>
            <el-input 
              v-model="productInfo.requirementNo" 
              placeholder="请输入产品技术要求编号"
              clearable
            />
          </div>
          <div class="form-group">
            <label class="form-label">产品名称：</label>
            <el-input 
              v-model="productInfo.name" 
              placeholder="请输入产品名称"
              clearable
            />
          </div>
          <div class="form-group">
            <label class="form-label">产品型号/规格及其划分说明：</label>
            <el-input 
              v-model="productInfo.modelSpecification" 
              type="textarea"
              :rows="3"
              placeholder="请输入产品型号/规格及其划分说明"
            />
          </div>
          <div class="form-group">
            <label class="form-label">适用标准：</label>
            <div class="standards-selector">
              <el-input 
                v-model="newStandard" 
                placeholder="输入标准号，如 GB 15810-2019"
                @keyup.enter="confirmStandard"
              />
              <el-button type="primary" @click="confirmStandard" icon="el-icon-check">
                确认
              </el-button>
            </div>
            <div class="selected-standards">
              <el-tag 
                v-for="(standard, index) in productInfo.standards" 
                :key="index" 
                closable
                @close="removeStandard(index)"
                class="standard-tag"
              >
                {{ standard }}
              </el-tag>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">标准信息：</label>
            <el-input 
              v-model="productInfo.standardInfo" 
              type="textarea"
              :rows="5"
              placeholder="标准信息将显示在这里"
            />
          </div>
        </div>
      </div>

      <!-- 性能指标 -->
      <div class="section-card">
        <div class="section-header">
          <h3><i class="el-icon-data-line"></i> 性能指标</h3>
        </div>
        <div class="section-content">
          <div 
            v-for="(indicator, index) in performanceIndicators" 
            :key="index" 
            class="indicator-item card-item"
            :class="getHeadingClass(indicator.headingLevel)"
          >
            <div class="item-header">
              <span class="item-number">{{ getIndicatorNumber(index) }}</span>
              <el-select 
                v-model="indicator.headingLevel" 
                placeholder="请选择标题级别"
                class="heading-level-select"
                @change="updateIndicatorNumbers"
              >
                <el-option label="一级标题" :value="1"></el-option>
                <el-option label="二级标题" :value="2"></el-option>
                <el-option label="三级标题" :value="3"></el-option>
              </el-select>
              <el-input 
                v-model="indicator.title" 
                placeholder="性能指标标题"
                class="item-title"
              />
              <el-button 
                type="danger" 
                icon="el-icon-delete" 
                circle
                @click="removeIndicator(index)"
              />
            </div>
            <div class="item-content">
              <el-input 
                v-model="indicator.content" 
                type="textarea"
                :rows="4"
                placeholder="请输入性能指标内容"
              />
            </div>
          </div>
          <div class="add-button-container">
            <el-dropdown @command="addIndicatorWithLevel">
              <el-button type="primary" plain icon="el-icon-plus">
                添加性能指标<i class="el-icon-arrow-down el-icon--right"></i>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="1">一级标题</el-dropdown-item>
                  <el-dropdown-item command="2">二级标题</el-dropdown-item>
                  <el-dropdown-item command="3">三级标题</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>

      <!-- 检验方法 -->
      <div class="section-card">
        <div class="section-header">
          <h3><i class="el-icon-check"></i> 检验方法</h3>
        </div>
        <div class="section-content">
          <div 
            v-for="(method, index) in testMethods" 
            :key="index" 
            class="method-item card-item"
            :class="getHeadingClass(method.headingLevel)"
          >
            <div class="item-header">
              <span class="item-number">{{ getMethodNumber(index) }}</span>
              <el-select 
                v-model="method.headingLevel" 
                placeholder="请选择标题级别"
                class="heading-level-select"
                @change="updateMethodNumbers"
              >
                <el-option label="一级标题" :value="1"></el-option>
                <el-option label="二级标题" :value="2"></el-option>
                <el-option label="三级标题" :value="3"></el-option>
              </el-select>
              <el-input 
                v-model="method.title" 
                placeholder="检验方法标题"
                class="item-title"
              />
              <el-button 
                type="danger" 
                icon="el-icon-delete" 
                circle
                @click="removeMethod(index)"
              />
            </div>
            <div class="item-content">
              <el-input 
                v-model="method.content" 
                type="textarea"
                :rows="4"
                placeholder="请输入检验方法内容"
              />
            </div>
          </div>
          <div class="add-button-container">
            <el-dropdown @command="addMethodWithLevel">
              <el-button type="primary" plain icon="el-icon-plus">
                添加检验方法<i class="el-icon-arrow-down el-icon--right"></i>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="1">一级标题</el-dropdown-item>
                  <el-dropdown-item command="2">二级标题</el-dropdown-item>
                  <el-dropdown-item command="3">三级标题</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>

      <!-- 术语 -->
      <div class="section-card">
        <div class="section-header">
          <h3><i class="el-icon-document"></i> 术语</h3>
        <div class="section-content">
          <div 
            v-for="(term, index) in terms" 
            :key="index" 
            class="term-item card-item"
            :class="getHeadingClass(term.headingLevel)"
          >
            <div class="item-header">
              <span class="item-number">{{ getTermNumber(index) }}</span>
              <el-select 
                v-model="term.headingLevel" 
                placeholder="请选择标题级别"
                class="heading-level-select"
                @change="updateTermNumbers"
              >
                <el-option label="一级标题" :value="1"></el-option>
                <el-option label="二级标题" :value="2"></el-option>
                <el-option label="三级标题" :value="3"></el-option>
              </el-select>
              <el-input 
                v-model="term.title" 
                placeholder="术语标题"
                class="item-title"
              />
              <el-button 
                type="danger" 
                icon="el-icon-delete" 
                circle
                @click="removeTerm(index)"
              />
            </div>
            <div class="item-content">
              <el-input 
                v-model="term.content" 
                type="textarea"
                :rows="3"
                placeholder="请输入术语定义内容"
              />
            </div>
          </div>
            <el-dropdown @command="addTermWithLevel">
              <el-button type="primary" plain icon="el-icon-plus">
                添加术语<i class="el-icon-arrow-down el-icon--right"></i>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="1">一级标题</el-dropdown-item>
                  <el-dropdown-item command="2">二级标题</el-dropdown-item>
                  <el-dropdown-item command="3">三级标题</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>

      <!-- 附录 -->
      <div class="section-card">
        <div class="section-header">
          <h3><i class="el-icon-document-copy"></i> 附录</h3>
        </div>
        <div class="section-content">
          <div 
            v-for="(appendix, index) in appendixes" 
            :key="index" 
            class="appendix-item card-item"
            :class="getHeadingClass(appendix.headingLevel)"
          >
            <div class="item-header">
              <span class="item-number">{{ getAppendixLetter(index) }}</span>
              <el-select 
                v-model="appendix.headingLevel" 
                placeholder="请选择标题级别"
                class="heading-level-select"
              >
                <el-option label="一级标题" :value="1"></el-option>
                <el-option label="二级标题" :value="2"></el-option>
                <el-option label="三级标题" :value="3"></el-option>
              </el-select>
              <el-input 
                v-model="appendix.title" 
                placeholder="附录标题"
                class="item-title"
              />
              <el-button 
                type="danger" 
                icon="el-icon-delete" 
                circle
                @click="removeAppendix(index)"
              />
            </div>
            <div class="item-content">
              <el-input 
                v-model="appendix.content" 
                type="textarea"
                :rows="5"
                placeholder="请输入附录内容"
              />
            </div>
          </div>
          <div class="add-button-container">
            <el-dropdown @command="addAppendixWithLevel">
              <el-button type="primary" plain icon="el-icon-plus">
                添加附录<i class="el-icon-arrow-down el-icon--right"></i>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="1">一级标题</el-dropdown-item>
                  <el-dropdown-item command="2">二级标题</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="editor-footer">
        <div class="action-buttons">
          <el-button type="primary" @click="exportToWord" icon="el-icon-document">
            导出Word文档
          </el-button>
          <el-button @click="resetForm" icon="el-icon-refresh-right">
            重置表单
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'MedicalTechRequirementEditor',
  props: {
    userInfo: {
      type: Object,
      default: () => ({})
    }
  },
  setup(props) {
const productInfo = ref({
  requirementNo: '',
  name: '',
  modelSpecification: '',
  standards: [],
  standardInfo: '' // 添加标准信息字段
})

    const newStandard = ref('')

    // 性能指标数组
    const performanceIndicators = ref([
      {
        title: '',
        content: '',
        headingLevel: 1
      }
    ])

    // 检验方法数组
    const testMethods = ref([
      {
        title: '',
        content: '',
        headingLevel: 1
      }
    ])

    // 术语数组
    const terms = ref([
      {
        title: '',
        content: '',
        headingLevel: 1
      }
    ])

    // 附录数组
    const appendixes = ref([
      {
        title: '',
        content: '',
        headingLevel: 1
      }
    ])

    // 添加标准
    const addStandard = () => {
      if (newStandard.value.trim()) {
        productInfo.value.standards.push(newStandard.value.trim())
        newStandard.value = ''
        ElMessage.success('标准添加成功')
      } else {
        ElMessage.warning('请输入标准号')
      }
    }

    // 移除标准
    const removeStandard = (index) => {
      productInfo.value.standards.splice(index, 1)
      ElMessage.success('标准移除成功')
    }

    // 添加性能指标
    const addIndicator = () => {
      performanceIndicators.value.push({
        title: '',
        content: '',
        headingLevel: 1
      })
      // 编号会自动重新计算，无需手动更新
    }

    // 添加带级别的性能指标
    const addIndicatorWithLevel = (level) => {
      performanceIndicators.value.push({
        title: '',
        content: '',
        headingLevel: parseInt(level)
      })
      // 编号会自动重新计算，无需手动更新
    }

    // 移除性能指标
    const removeIndicator = (index) => {
      performanceIndicators.value.splice(index, 1)
      // 编号会自动重新计算，无需手动更新
    }

    // 更新性能指标编号（仅用于标题级别变化时）
    const updateIndicatorNumbers = () => {
      // 当标题级别变化时，Vue会自动重新渲染，getIndicatorNumber会被重新调用
      // 无需手动修改数组，避免触发递归更新
    }

    // 获取性能指标编号
    const getIndicatorNumber = (index) => {
      const current = performanceIndicators.value[index]
      if (current.headingLevel === 1) {
        // 计算一级标题的数量
        const parentCount = performanceIndicators.value.slice(0, index + 1).filter(item => item.headingLevel === 1).length
        return `${parentCount}.`
      } else if (current.headingLevel === 2) {
        // 找到上一个一级标题
        let parentIndex = -1
        for (let i = index - 1; i >= 0; i--) {
          if (performanceIndicators.value[i].headingLevel === 1) {
            parentIndex = i
            break
          }
        }
        
        if (parentIndex === -1) {
          // 如果没有找到父级标题，作为一级标题处理
          const parentCount = performanceIndicators.value.slice(0, index + 1).filter(item => item.headingLevel <= 2 && item.headingLevel === 2).length
          return `${parentCount}.`
        }
        
        // 计算一级标题的数量
        const parentCount = performanceIndicators.value.slice(0, parentIndex + 1).filter(item => item.headingLevel === 1).length
        // 计算该一级标题下的二级标题数量
        const childCount = performanceIndicators.value.slice(parentIndex + 1, index + 1).filter(item => item.headingLevel === 2).length
        return `${parentCount}.${childCount}.`
      } else if (current.headingLevel === 3) {
        // 找到上一个一级标题和二级标题
        let parentIndex = -1
        let childIndex = -1
        
        for (let i = index - 1; i >= 0; i--) {
          if (performanceIndicators.value[i].headingLevel === 1 && parentIndex === -1) {
            parentIndex = i
          }
          if (performanceIndicators.value[i].headingLevel === 2 && childIndex === -1 && parentIndex !== -1) {
            childIndex = i
            break
          }
        }
        
        if (parentIndex === -1) {
          // 如果没有找到父级标题，作为一级标题处理
          const parentCount = performanceIndicators.value.slice(0, index + 1).filter(item => item.headingLevel <= 3 && item.headingLevel === 3).length
          return `${parentCount}.`
        }
        
        if (childIndex === -1) {
          // 如果没有找到子级标题，作为二级标题处理
          const parentCount = performanceIndicators.value.slice(0, parentIndex + 1).filter(item => item.headingLevel === 1).length
          const childCount = performanceIndicators.value.slice(parentIndex + 1, index + 1).filter(item => item.headingLevel <= 3 && item.headingLevel >= 2).length
          return `${parentCount}.${childCount}.`
        }
        
        // 计算一级标题的数量
        const parentCount = performanceIndicators.value.slice(0, parentIndex + 1).filter(item => item.headingLevel === 1).length
        // 计算该一级标题下的二级标题数量
        const childCount = performanceIndicators.value.slice(parentIndex + 1, childIndex + 1).filter(item => item.headingLevel === 2).length
        // 计算该二级标题下的三级标题数量
        const grandChildCount = performanceIndicators.value.slice(childIndex + 1, index + 1).filter(item => item.headingLevel === 3).length
        return `${parentCount}.${childCount}.${grandChildCount}.`
      }
    }

    // 添加检验方法
    const addMethod = () => {
      testMethods.value.push({
        title: '',
        content: '',
        headingLevel: 1
      })
      // 编号会自动重新计算，无需手动更新
    }

    // 添加带级别的检验方法
    const addMethodWithLevel = (level) => {
      testMethods.value.push({
        title: '',
        content: '',
        headingLevel: parseInt(level)
      })
      // 编号会自动重新计算，无需手动更新
    }

    // 移除检验方法
    const removeMethod = (index) => {
      testMethods.value.splice(index, 1)
      // 编号会自动重新计算，无需手动更新
    }

    // 更新检验方法编号（仅用于标题级别变化时）
    const updateMethodNumbers = () => {
      // 当标题级别变化时，Vue会自动重新渲染，getMethodNumber会被重新调用
      // 无需手动修改数组，避免触发递归更新
    }

    // 获取检验方法编号
    const getMethodNumber = (index) => {
      const current = testMethods.value[index]
      if (current.headingLevel === 1) {
        // 计算一级标题的数量
        const parentCount = testMethods.value.slice(0, index + 1).filter(item => item.headingLevel === 1).length
        return `${parentCount}.`
      } else if (current.headingLevel === 2) {
        // 找到上一个一级标题
        let parentIndex = -1
        for (let i = index - 1; i >= 0; i--) {
          if (testMethods.value[i].headingLevel === 1) {
            parentIndex = i
            break
          }
        }
        
        if (parentIndex === -1) {
          // 如果没有找到父级标题，作为一级标题处理
          const parentCount = testMethods.value.slice(0, index + 1).filter(item => item.headingLevel <= 2 && item.headingLevel === 2).length
          return `${parentCount}.`
        }
        
        // 计算一级标题的数量
        const parentCount = testMethods.value.slice(0, parentIndex + 1).filter(item => item.headingLevel === 1).length
        // 计算该一级标题下的二级标题数量
        const childCount = testMethods.value.slice(parentIndex + 1, index + 1).filter(item => item.headingLevel === 2).length
        return `${parentCount}.${childCount}.`
      } else if (current.headingLevel === 3) {
        // 找到上一个一级标题和二级标题
        let parentIndex = -1
        let childIndex = -1
        
        for (let i = index - 1; i >= 0; i--) {
          if (testMethods.value[i].headingLevel === 1 && parentIndex === -1) {
            parentIndex = i
          }
          if (testMethods.value[i].headingLevel === 2 && childIndex === -1 && parentIndex !== -1) {
            childIndex = i
            break
          }
        }
        
        if (parentIndex === -1) {
          // 如果没有找到父级标题，作为一级标题处理
          const parentCount = testMethods.value.slice(0, index + 1).filter(item => item.headingLevel <= 3 && item.headingLevel === 3).length
          return `${parentCount}.`
        }
        
        if (childIndex === -1) {
          // 如果没有找到子级标题，作为二级标题处理
          const parentCount = testMethods.value.slice(0, parentIndex + 1).filter(item => item.headingLevel === 1).length
          const childCount = testMethods.value.slice(parentIndex + 1, index + 1).filter(item => item.headingLevel <= 3 && item.headingLevel >= 2).length
          return `${parentCount}.${childCount}.`
        }
        
        // 计算一级标题的数量
        const parentCount = testMethods.value.slice(0, parentIndex + 1).filter(item => item.headingLevel === 1).length
        // 计算该一级标题下的二级标题数量
        const childCount = testMethods.value.slice(parentIndex + 1, childIndex + 1).filter(item => item.headingLevel === 2).length
        // 计算该二级标题下的三级标题数量
        const grandChildCount = testMethods.value.slice(childIndex + 1, index + 1).filter(item => item.headingLevel === 3).length
        return `${parentCount}.${childCount}.${grandChildCount}.`
      }
    }

    // 添加术语
    const addTerm = () => {
      terms.value.push({
        title: '',
        content: '',
        headingLevel: 1
      })
      // 编号会自动重新计算，无需手动更新
    }

    // 添加带级别的术语
    const addTermWithLevel = (level) => {
      terms.value.push({
        title: '',
        content: '',
        headingLevel: parseInt(level)
      })
      // 编号会自动重新计算，无需手动更新
    }

    // 移除术语
    const removeTerm = (index) => {
      terms.value.splice(index, 1)
      // 编号会自动重新计算，无需手动更新
    }

    // 更新术语编号（仅用于标题级别变化时）
    const updateTermNumbers = () => {
      // 当标题级别变化时，Vue会自动重新渲染，getTermNumber会被重新调用
      // 无需手动修改数组，避免触发递归更新
    }

    // 获取术语编号
    const getTermNumber = (index) => {
      const current = terms.value[index]
      if (current.headingLevel === 1) {
        // 计算一级标题的数量
        const parentCount = terms.value.slice(0, index + 1).filter(item => item.headingLevel === 1).length
        return `${parentCount}.`
      } else if (current.headingLevel === 2) {
        // 找到上一个一级标题
        let parentIndex = -1
        for (let i = index - 1; i >= 0; i--) {
          if (terms.value[i].headingLevel === 1) {
            parentIndex = i
            break
          }
        }
        
        if (parentIndex === -1) {
          // 如果没有找到父级标题，作为一级标题处理
          const parentCount = terms.value.slice(0, index + 1).filter(item => item.headingLevel <= 2 && item.headingLevel === 2).length
          return `${parentCount}.`
        }
        
        // 计算一级标题的数量
        const parentCount = terms.value.slice(0, parentIndex + 1).filter(item => item.headingLevel === 1).length
        // 计算该一级标题下的二级标题数量
        const childCount = terms.value.slice(parentIndex + 1, index + 1).filter(item => item.headingLevel === 2).length
        return `${parentCount}.${childCount}.`
      } else if (current.headingLevel === 3) {
        // 找到上一个一级标题和二级标题
        let parentIndex = -1
        let childIndex = -1
        
        for (let i = index - 1; i >= 0; i--) {
          if (terms.value[i].headingLevel === 1 && parentIndex === -1) {
            parentIndex = i
          }
          if (terms.value[i].headingLevel === 2 && childIndex === -1 && parentIndex !== -1) {
            childIndex = i
            break
          }
        }
        
        if (parentIndex === -1) {
          // 如果没有找到父级标题，作为一级标题处理
          const parentCount = terms.value.slice(0, index + 1).filter(item => item.headingLevel <= 3 && item.headingLevel === 3).length
          return `${parentCount}.`
        }
        
        if (childIndex === -1) {
          // 如果没有找到子级标题，作为二级标题处理
          const parentCount = terms.value.slice(0, parentIndex + 1).filter(item => item.headingLevel === 1).length
          const childCount = terms.value.slice(parentIndex + 1, index + 1).filter(item => item.headingLevel <= 3 && item.headingLevel >= 2).length
          return `${parentCount}.${childCount}.`
        }
        
        // 计算一级标题的数量
        const parentCount = terms.value.slice(0, parentIndex + 1).filter(item => item.headingLevel === 1).length
        // 计算该一级标题下的二级标题数量
        const childCount = terms.value.slice(parentIndex + 1, childIndex + 1).filter(item => item.headingLevel === 2).length
        // 计算该二级标题下的三级标题数量
        const grandChildCount = terms.value.slice(childIndex + 1, index + 1).filter(item => item.headingLevel === 3).length
        return `${parentCount}.${childCount}.${grandChildCount}.`
      }
    }

    // 添加附录
    const addAppendix = () => {
      appendixes.value.push({
        title: '',
        content: '',
        headingLevel: 1
      })
      // 编号会自动重新计算，无需手动更新
    }

    // 添加带级别的附录
    const addAppendixWithLevel = (level) => {
      appendixes.value.push({
        title: '',
        content: '',
        headingLevel: parseInt(level)
      })
      // 编号会自动重新计算，无需手动更新
    }

    // 移除附录
    const removeAppendix = (index) => {
      appendixes.value.splice(index, 1)
      // 编号会自动重新计算，无需手动更新
    }

    // 更新附录编号（仅用于标题级别变化时）
    const updateAppendixNumbers = () => {
      // 当标题级别变化时，Vue会自动重新渲染，getAppendixLetter会被重新调用
      // 无需手动修改数组，避免触发递归更新
    }

    // 获取附录字母标识
    const getAppendixLetter = (index) => {
      return String.fromCharCode(65 + index) // A, B, C...
    }

    // 获取标题样式类
    const getHeadingClass = (level) => {
      switch (level) {
        case 1:
          return 'heading-level-1'
        case 2:
          return 'heading-level-2'
        case 3:
          return 'heading-level-3'
        default:
          return 'heading-level-1'
      }
    }
const exportToWord = async () => {
  try {
    // 参数验证
    if (!productInfo.value.name?.trim()) {
      throw new Error('产品名称不能为空');
    }

    productInfo.value.modelSpecification= productInfo.value.standardInfo;
    // 构造导出的数据
    const exportData = {
      productInfo: productInfo.value,
      performanceIndicators: performanceIndicators.value,
      testMethods: testMethods.value,
      terms: terms.value,
      appendixes: appendixes.value
    }
    
    // 调用后端API导出Word文档
    const response = await request({
      url: '/api/export_technical_requirement',
      method: 'POST',
      data: exportData,
      responseType: 'blob'
    })
    
    // 处理响应 - 现在response直接是Blob对象
    if (!response) {
      throw new Error('请求失败: 无效的响应数据');
    }

    // 设置默认文件名
    let filename = `${productInfo.value.name}技术报表.docx`;
    
    // 创建下载链接
    const blob = response; // 直接使用response作为Blob对象
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    link.style.display = 'none'
    
    // 添加到DOM并触发点击
    document.body.appendChild(link)
    link.click()
    
    // 清理
    setTimeout(() => {
      document.body.removeChild(link)
      window.URL.revokeObjectURL(url)
    }, 100)
    
    ElMessage.success('Word文档导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error(error.message || '导出失败，请重试')
  }
}
    // 确认标准并获取信息
    const confirmStandard = async () => {
      if (newStandard.value.trim()) {
        try {
          const response = await request({
            url: '/api/getTechinfo',
            method: 'GET',
            params: {
              standard_no: newStandard.value.trim()
            }
          })
          
          if (response.code === 200) {
            // 将标准添加到已选标准列表
            productInfo.value.standards.push(newStandard.value.trim())
            newStandard.value = ''
            
 // 将标准添加到已选标准列表
        productInfo.value.standards.push(newStandard.value.trim())
        newStandard.value = ''
        
        console.log('info', response.standardInfo)
        // 处理标准信息
        if (response.standardInfo) {
          // 将standardInfo中的内容追加到标准信息输入框
          console.log('Received:', response.standardInfo)
          if (productInfo.value.standardInfo) {
            // 如果已有内容，先添加分隔符
            productInfo.value.standardInfo += '\n\n' + '='.repeat(50) + '\n\n'
          }
          
          // 英文到中文的字段名映射表
          const fieldMapping = {
            implement_date: '实施日期',
            standard_name: '标准名称',
            iso_standard_ref: '国际标准参考',
            publish_date: '发布日期',
            standard_no: '标准编号',
            standard_status: '标准状态',
            standard_type: '标准类型',
            standard_category: '标准类别',
            standard_level: '标准级别',
            standard_scope: '标准范围',
            standard_committee: '标准委员会',
            standard_agency: '标准机构',
            english_name: '英文名称',
          }
          
          // 直接处理单个对象（不再使用forEach）
          // 将对象转换为字符串格式显示
          for (const [key, value] of Object.entries(response.standardInfo)) {
            // 使用映射表转换字段名，如果没有映射则使用原英文名称
            const chineseFieldName = fieldMapping[key] || key;
            productInfo.value.standardInfo += `${chineseFieldName}: ${value}\n`
          }
        }
        
            
            // 处理术语定义
            if (response.termDefinitions && response.termDefinitions.length > 0) {
              // 清空现有的术语
              terms.value = []
              
              // 将termDefinitions中的内容赋值到术语输入框
              response.termDefinitions.forEach((termDef, index) => {
                terms.value.push({
                  title: "4."+(index+1)+"."+termDef.term_name,
                  content: termDef.definition,
                  headingLevel: 1
                })
                
              })
            }
            
            ElMessage.success('标准查询成功')
          } else {
            ElMessage.error(response.message || '查询失败')
          }
        } catch (error) {
          console.error('查询标准信息失败:', error)
          ElMessage.error('查询失败，请检查网络连接或标准编号是否正确')
        }
      } else {
        ElMessage.warning('请输入标准号')
      }
    }
    // 重置表单
    const resetForm = () => {
      ElMessageBox.confirm('确定要重置表单吗？所有未保存的内容将会丢失。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 重置产品信息
        productInfo.value = {
          requirementNo: '',
          name: '',
          modelSpecification: '',
          standards: []
        }
        newStandard.value = ''
        
        // 重置各章节内容
        performanceIndicators.value = [
          {
            title: '',
            content: '',
            headingLevel: 1
          }
        ]
        testMethods.value = [
          {
            title: '',
            content: '',
            headingLevel: 1
          }
        ]
        terms.value = [
          {
            title: '',
            content: '',
            headingLevel: 1
          }
        ]
        appendixes.value = [
          {
            title: '',
            content: '',
            headingLevel: 1
          }
        ]
        
        ElMessage.success('表单已重置')
      }).catch(() => {
        // 取消重置
      })
    }

    // 检查用户是否有编辑权限
    const hasEditPermission = computed(() => {
      // 高级权限(角色2)和专用用户权限(角色5)可以进入技术要求数据库
      return [2, 5].includes(props.userInfo?.role)
    })

    return {
       productInfo,
      newStandard,
      performanceIndicators,
      testMethods,
      terms,
      appendixes,
      addStandard,
      removeStandard,
      hasEditPermission,
      confirmStandard,
      addStandard,
      removeStandard,
      addIndicator,
      addIndicatorWithLevel,
      removeIndicator,
      getIndicatorNumber,
      updateIndicatorNumbers,
      addMethod,
      addMethodWithLevel,
      removeMethod,
      getMethodNumber,
      updateMethodNumbers,
      addTerm,
      addTermWithLevel,
      removeTerm,
      getTermNumber,
      updateTermNumbers,
      addAppendix,
      addAppendixWithLevel,
      removeAppendix,
      getAppendixLetter,
      updateAppendixNumbers,
      getHeadingClass,
      exportToWord,
      resetForm
    }
  }
}
</script>

<style scoped>
.tech-requirement-editor {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.editor-header {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 10px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.editor-header h2 {
  margin-bottom: 10px;
  font-size: 28px;
  font-weight: 600;
}

.editor-header p {
  font-size: 16px;
  opacity: 0.9;
}

.editor-container {
  background-color: white;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 20px;
}

.section-card {
  margin-bottom: 25px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.section-card:hover {
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.section-header {
  background-color: #f8f9fa;
  padding: 15px 20px;
  border-bottom: 1px solid #e0e0e0;
}

.section-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
}

.section-header h3 i {
  margin-right: 10px;
  color: #667eea;
}

.section-content {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
}

.standards-selector {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.selected-standards {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.standard-tag {
  background-color: #e3f2fd;
  color: #1976d2;
  border-color: #bbdefb;
}

.card-item {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  background-color: #fafafa;
  transition: all 0.3s ease;
}

.card-item:hover {
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  border-color: #d0d0d0;
}

.item-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  flex-wrap: wrap;
  gap: 10px;
}

.item-number {
  font-weight: 600;
  color: #667eea;
  min-width: 50px;
}

.heading-level-select {
  width: 120px;
}

.item-title {
  flex: 1;
  min-width: 200px;
}

.item-content {
  margin-top: 15px;
}

.add-button-container {
  text-align: right;
  margin-top: 10px;
}

.editor-footer {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
}

/* 标题级别样式 */
.heading-level-1 {
  border-left: 4px solid #667eea;
}

.heading-level-2 {
  border-left: 4px solid #f093fb;
  margin-left: 20px;
}

.heading-level-3 {
  border-left: 4px solid #4facfe;
  margin-left: 40px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .tech-requirement-editor {
    padding: 10px;
  }
  
  .editor-header {
    padding: 15px;
  }
  
  .editor-header h2 {
    font-size: 24px;
  }
  
  .editor-container {
    padding: 15px;
  }
  
  .section-content {
    padding: 15px;
  }
  
  .standards-selector {
    flex-direction: column;
  }
  
  .item-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .heading-level-select,
  .item-title {
    width: 100%;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .heading-level-2 {
    margin-left: 10px;
  }
  
  .heading-level-3 {
    margin-left: 20px;
  }
}
</style>