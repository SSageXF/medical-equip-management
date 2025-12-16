<template>
  <div class="standard-detail-page">
    <h2>标准详情 - {{ detail?.standard_no || '-' }}</h2>

    <div v-if="loading">加载中...</div>

    <div v-else>
      <div v-if="error" class="error-msg">{{ error }}</div>

      <div v-else>
        <p><strong>附件数量：</strong>{{ detail.appendix_count }}</p>

        <div class="appendix-list">
          <h3>附录/明细</h3>
          <ul>
            <li v-for="item in detail.details" :key="item.appendix_id">
              <strong>附录 {{ item.appendix_id }}：</strong> {{ item.appendix_data }}
            </li>
          </ul>
        </div>

        <div class="actions">
          <button @click="goBack">返回</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getStandardDetail } from '@/api/standard';

const route = useRoute();
const router = useRouter();
const standard_no = route.params.standard_no || route.query.standard_no || '';

const loading = ref(true);
const error = ref('');
const detail = ref({ details: [], appendix_count: 0, standard_no });

const fetchDetail = async () => {
  loading.value = true;
  error.value = '';
  try {
    const res = await getStandardDetail(standard_no);
    if (res.code === 200) {
      detail.value = res.data;
    } else {
      error.value = res.message || '获取详情失败';
    }
  } catch (err) {
    error.value = '网络错误，请稍后重试';
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchDetail();
});

const goBack = () => {
  router.back();
};
</script>

<style scoped>
.standard-detail-page { padding: 16px; }
.error-msg { color: red; }
.appendix-list { margin-top: 12px; }
</style>
