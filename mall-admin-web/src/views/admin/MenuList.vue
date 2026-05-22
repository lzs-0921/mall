<template>
  <div class="page">
    <h2>菜单树</h2>
    <el-tree
      :data="tree"
      node-key="id"
      :props="{ label: 'name', children: 'children' }"
      default-expand-all
    >
      <template #default="{ data }">
        <span>
          {{ data.name }}
          <el-tag v-if="data.type === 1" size="small" type="info">目录</el-tag>
          <el-tag v-else-if="data.type === 2" size="small">菜单</el-tag>
          <el-tag v-else size="small" type="success">{{ data.permCode }}</el-tag>
        </span>
      </template>
    </el-tree>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { menuTree } from '@/api/menu';
import type { MenuVO } from '@/types/user';

const tree = ref<MenuVO[]>([]);

onMounted(async () => {
  tree.value = await menuTree();
});
</script>

<style scoped>
.page { padding: 16px; }
</style>
