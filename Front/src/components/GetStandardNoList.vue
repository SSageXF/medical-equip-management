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
            <tr v-for="item in paginatedData" :key="item.fileId || item.id || item.standard_no">
              <td>{{ item.standard_no }}</td>
              <td>{{ item.standard_name || '-' }}</td>
              <td>{{ item.input_time || '-' }}</td>
              <td class="action-cell">
                <button v-if="userInfo?.role === 2" class="btn edit" @click="$emit('edit', item)">编辑</button>
                <button class="btn view-btn" @click="$emit('view-detail', item)">详情</button>
                <button v-if="userInfo?.role === 2" class="btn danger delete-btn" @click="$emit('delete', item)">删除</button>
                <button v-if="userInfo?.role === 5" class="btn equipment-btn" @click="$emit('equipment', item)">更改使用设备</button>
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
      allStandardNos: [], // 后端返回的完整标准编号列表（字符串数组）
      standardList: [], // 存储完整的标准信息列表
      detailCache: {}, // { [standard_no]: {fileId, standard_no, standard_name, input_time, ...} }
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
    /**
     * Invalidate cached detail for a standard number.
     * Useful when backend re-import causes fileId to change.
     */
    invalidateDetailCache(standardNo) {
      const key = String(standardNo ?? '').trim()
      if (!key) return
      if (this.detailCache && Object.prototype.hasOwnProperty.call(this.detailCache, key)) {
        delete this.detailCache[key]
      }
    },

    /**
     * Force re-fetch list and details (clears cache).
     * Can be called from parent via ref.
     */
    async refresh(keyword = '') {
      this.detailCache = {}
      await this.fetchStandardNoList(keyword)
      await this.hydrateCurrentPageDetails()
    },

    normalizeStandardItem(item) {
      if (!item || typeof item !== 'object') return item
      const standard_no = item.standard_no ?? item.standardNo ?? item.id ?? item.fileId
      const standard_name = item.standard_name ?? item.standardName
      const input_time = item.input_time ?? item.inputTime
      const id = item.id ?? item.fileId
      const fileId = item.fileId ?? item.id
      return { ...item, standard_no, standard_name, input_time, id, fileId }
    },

    normalizeKw(s) {
      return String(s ?? '').trim().toLowerCase().replace(/\s+/g, '')
    },

    async hydrateCurrentPageDetails() {
      const rows = this.paginatedData
      if (!Array.isArray(rows) || rows.length === 0) return

      for (const row of rows) {
        const standardNo = row?.standard_no
        if (!standardNo) continue

        // 已有详情则直接填充
        const cached = this.detailCache?.[standardNo]
        if (cached) {
          Object.assign(row, cached)
          continue
        }

        // 已经有关键字段也不必再查
        if (row.fileId != null && row.standard_name) continue

        const res = await searchStandards(standardNo)
        if (res?.code === 200 && res?.data) {
          const normalized = this.normalizeStandardItem(res.data)
          this.detailCache[standardNo] = normalized
          Object.assign(row, normalized)
        }
      }
    },

    async fetchStandardNoList(keyword = '', options = {}) {
      try {
        this.loading = true
        this.error = ''

        if (options?.clearCache) {
          this.detailCache = {}
        }

        const kw = String(keyword ?? '').trim()

        // 获取标准编号列表（一次性），并兼容后端直接返回对象列表的情况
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
          this.allStandardNos = []
          this.standardList = []
          return
        }

        // 若后端已返回完整对象列表（含 standard_no），直接使用（无需额外请求）
        if (typeof list[0] === 'object' && list[0] !== null && ('standard_no' in list[0] || 'standardNo' in list[0] || 'id' in list[0] || 'fileId' in list[0])) {
          this.standardList = list.map(this.normalizeStandardItem)
          this.currentPage = 1
          return
        }

        // 后端返回的是“标准编号字符串列表”
        this.allStandardNos = list.map((v) => String(v))

        // 关键词搜索：前端在编号列表中模糊过滤，确保能展示“所有匹配项”
        const nkw = this.normalizeKw(kw)
        const filtered = nkw
          ? this.allStandardNos.filter((no) => this.normalizeKw(no).includes(nkw))
          : this.allStandardNos

        // 先把所有匹配编号都展示出来（避免一次性请求过多导致缺项）
        this.standardList = filtered.map((no) => this.normalizeStandardItem({ standard_no: no }))
        this.currentPage = 1

        // 只对当前页做详情补全（标准名称/录入时间/fileId），提升稳定性
        await this.hydrateCurrentPageDetails()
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
      // 翻页时再补全该页详情
      this.hydrateCurrentPageDetails()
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

.action-cell {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.delete-btn {
  padding-left: 14px;
  padding-right: 14px;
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