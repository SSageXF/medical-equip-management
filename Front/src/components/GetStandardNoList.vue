<template>
  <div class="standard-no-list">
    <!-- 加载提示 -->
    <div v-if="loading" class="loading">加载中...</div>
    
    <!-- 错误提示 -->
    <div v-else-if="error" class="error">{{ error }}</div>
    
    <!-- 数据列表 -->
    <div v-else>
      <div class="result-table-container" v-if="paginatedData.length > 0 || hasLoaded">
        <table class="result-table">
          <thead>
            <tr>
              <th>标准编号</th>
              <th>标准名称</th>
              <th>录入时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in paginatedData" :key="item.standard_no">
              <td>{{ item.standard_no }}</td>
              <td>{{ item.standard_name || '-' }}</td>
              <td>{{ item.input_time || '-' }}</td>
              <td>
                <button v-if="userInfo?.role === 2" class="btn edit" @click="$emit('edit', item)">编辑</button>
                <button class="btn view-btn" @click="$emit('view-detail', item)">详情</button>
                <button v-if="[2].includes(userInfo?.role)" class="btn equipment-btn" @click="$emit('equipment', item)">更改使用设备</button>
                <button v-if="[3,4,5,6].includes(userInfo?.role)" class="btn danger" @click="$emit('report', item)">报错</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      
      <!-- 分页组件 -->
      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          @current-change="handlePageChange"
          :current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next, jumper"
          background
        />
      </div>
      
      <!-- 无数据提示 -->
      <div v-if="total === 0 && hasLoaded" class="no-data">暂无数据</div>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'
import { searchStandards } from '@/api/standard'

export default {
  name: 'GetStandardNoList',
  props: {
    userInfo: {
      type: Object,
      default: () => ({})
    }
  },
  data() {
    return {
      loading: false,
      error: '',
      hasLoaded: false,
      standardList: [], // 存储完整的标准信息列表
      currentPage: 1,
      pageSize: 5
    }
  },
  computed: {
    total() {
      return this.standardList.length
    },
    paginatedData() {
      const start = (this.currentPage - 1) * this.pageSize
      const end = start + this.pageSize
      return this.standardList.slice(start, end)
    }
  },
  methods: {
    normalizeStandardItem(item) {
      if (!item || typeof item !== 'object') return item
      const standard_no = item.standard_no ?? item.standardNo ?? item.id ?? item.fileId
      const standard_name = item.standard_name ?? item.standardName
      const input_time = item.input_time ?? item.inputTime
      const id = item.id ?? item.fileId
      const fileId = item.fileId ?? item.id
      return { ...item, standard_no, standard_name, input_time, id, fileId }
    },

    async fetchStandardNoList(keyword = '') {
      try {
        this.loading = true
        this.error = ''

        const kw = String(keyword ?? '').trim()

        // 关键词搜索：直接用 searchStandards，结果仍走本组件分页渲染
        if (kw) {
          const res = await searchStandards(kw)
          if (res?.code === 200) {
            const data = res.data
            const list = Array.isArray(data) ? data : (data ? [data] : [])
            this.standardList = list.map(this.normalizeStandardItem)
            this.currentPage = 1
            return
          }
          this.standardList = []
          this.error = res?.message || '搜索失败'
          return
        }
        
        // 首先获取标准编号列表
        const response = await request.get('/api/get_standard_no_list')
        const code = response?.code ?? 200
        const raw = response?.data ?? response

        if (code !== 200) {
          this.standardList = []
          this.error = response?.message || '获取失败'
          return
        }

        const list = Array.isArray(raw) ? raw : []
        if (list.length === 0) {
          this.standardList = []
          return
        }

        // 若后端已返回完整对象列表（含 standard_no），直接使用
        if (typeof list[0] === 'object' && list[0] !== null && ('standard_no' in list[0] || 'standardNo' in list[0] || 'id' in list[0] || 'fileId' in list[0])) {
          this.standardList = list.map(this.normalizeStandardItem)
          // 切换数据源后回到第一页，避免空页
          this.currentPage = 1
          return
        }

        // 否则按“编号列表”处理：逐个 searchStandards 拉详情
        const standardNos = list.map((v) => String(v))
        const searchPromises = standardNos.map((no) => searchStandards(no))
        const searchResults = await Promise.all(searchPromises)

        const detailedStandards = searchResults.flatMap((result) => {
          if (!result || result.code !== 200 || !result.data) return []
          return Array.isArray(result.data) ? result.data : [result.data]
        })

        this.standardList = detailedStandards.map(this.normalizeStandardItem)
        this.currentPage = 1
      } catch (error) {
        this.standardList = []
        this.error = '网络错误，请稍后重试'
      } finally {
        this.loading = false
        this.hasLoaded = true
      }
    },
    handlePageChange(page) {
      this.currentPage = page
    }
  },
  mounted() {
    this.fetchStandardNoList()
  }
}
</script>

<style scoped>
.standard-no-list {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  background-color: #fff;
}

.loading, .error, .no-data {
  text-align: center;
  padding: 20px;
  color: #999;
}

.error {
  color: var(--md-sys-color-error);
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.no-data {
  text-align: center;
  padding: 20px;
  color: #999;
}
</style>