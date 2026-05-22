<template>
  <div class="page">
    <h2>角色列表</h2>
    <el-table :data="rows" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="description" label="说明" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button
            v-if="userStore.hasPerm('role:delete')"
            size="small"
            type="danger"
            @click="onDelete(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { deleteRole, listRoles } from '@/api/role';
import type { RoleVO } from '@/types/user';
import { useUserStore } from '@/stores/user';

const userStore = useUserStore();
const rows = ref<RoleVO[]>([]);

async function load() {
  rows.value = await listRoles();
}

async function onDelete(row: RoleVO) {
  await ElMessageBox.confirm(`确认删除角色 ${row.name}?`, '提示', { type: 'warning' });
  await deleteRole(row.id);
  ElMessage.success('已删除');
  load();
}

onMounted(load);
</script>

<style scoped>
.page { padding: 16px; }
</style>
