<template>
  <div class="home">
    <h1>Mall Portal</h1>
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
.home { padding: 40px; }
pre { background: #f5f5f5; padding: 12px; }
</style>
