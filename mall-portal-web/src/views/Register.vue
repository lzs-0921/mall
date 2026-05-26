<template>
  <div class="register-page">
    <el-card class="box">
      <h2>注册</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" @submit.prevent>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="submit">注册</el-button>
          <el-button link @click="$router.push('/login')">已有账号去登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { useUserStore } from '@/stores/user';

const router = useRouter();
const userStore = useUserStore();
const formRef = ref<FormInstance>();
const loading = ref(false);
const form = reactive({ username: '', password: '', nickname: '' });
const rules: FormRules = {
  username: [
    { required: true, message: '用户名必填', trigger: 'blur' },
    { min: 4, max: 32, message: '长度 4-32', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9_]+$/, message: '仅允许字母数字下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '密码必填', trigger: 'blur' },
    { min: 6, max: 32, message: '长度 6-32', trigger: 'blur' }
  ]
};

async function submit() {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;
  loading.value = true;
  try {
    await userStore.register(form);
    ElMessage.success('注册成功');
    router.replace('/');
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.register-page { display: flex; justify-content: center; padding: 60px 16px; }
.box { width: 400px; }
</style>
