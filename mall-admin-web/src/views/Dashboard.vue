<template>
  <div class="dashboard">
    <h1>Mall Admin Dashboard</h1>
    <el-button type="primary" @click="ping">检查后端</el-button>
    <pre v-if="result">{{ result }}</pre>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { getHealth, type HealthVO } from '@/api/health';

const result = ref<HealthVO | null>(null);

async function ping() {
  result.value = await getHealth();
}
</script>

<style scoped>
.dashboard { padding: 40px; }
pre { background: #f5f5f5; padding: 12px; }
</style>
