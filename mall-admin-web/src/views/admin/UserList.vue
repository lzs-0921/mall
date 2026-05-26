<template>
  <div class="page">
    <h2>用户列表</h2>
    <el-table :data="state.records" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button
            v-if="userStore.hasPerm('user:edit')"
            size="small"
            :type="row.status === 1 ? 'warning' : 'success'"
            @click="toggle(row)"
          >
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      style="margin-top: 16px"
      :current-page="query.pageNum"
      :page-size="query.pageSize"
      :total="state.total"
      layout="prev, pager, next, total"
      @current-change="onPage"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import { changeUserStatus, pageUsers } from '@/api/admin-user';
import type { PageVO, UserQueryDTO, UserVO } from '@/types/user';
import { useUserStore } from '@/stores/user';

const userStore = useUserStore();
const query = reactive<UserQueryDTO>({ pageNum: 1, pageSize: 10 });
const state = reactive<PageVO<UserVO>>({ records: [], total: 0, pageNum: 1, pageSize: 10, pages: 0 });

async function load() {
  const r = await pageUsers(query);
  Object.assign(state, r);
}

function onPage(p: number) {
  query.pageNum = p;
  load();
}

async function toggle(row: UserVO) {
  await changeUserStatus(row.id, row.status === 1 ? 0 : 1);
  ElMessage.success('已更新');
  load();
}

onMounted(load);
</script>

<style scoped>
.page { padding: 16px; }
</style>
