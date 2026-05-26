import { defineStore } from 'pinia';
import { computed, ref } from 'vue';
import {
  getMe,
  login as loginApi,
  logout as logoutApi,
  register as registerApi
} from '@/api/user';
import type { UserDetailVO, UserLoginDTO, UserRegisterDTO } from '@/types/user';
import { clearToken, getToken, setToken } from '@/utils/auth';

export const useUserStore = defineStore('user', () => {
  const detail = ref<UserDetailVO | null>(null);
  const isLogin = computed(() => !!getToken() && !!detail.value);
  const roles = computed(() => detail.value?.roles ?? []);
  const perms = computed(() => detail.value?.perms ?? []);

  async function login(dto: UserLoginDTO) {
    const vo = await loginApi(dto);
    setToken(vo.token);
    detail.value = vo.userDetail;
  }

  async function register(dto: UserRegisterDTO) {
    const vo = await registerApi(dto);
    setToken(vo.token);
    detail.value = vo.userDetail;
  }

  async function logout() {
    try { await logoutApi(); } catch (_) { /* token may already be invalid */ }
    clearToken();
    detail.value = null;
  }

  async function loadMe() {
    if (!getToken()) {
      detail.value = null;
      return;
    }
    try {
      detail.value = await getMe();
    } catch (_) {
      clearToken();
      detail.value = null;
    }
  }

  function hasPerm(code: string): boolean {
    return perms.value.includes(code);
  }

  return { detail, isLogin, roles, perms, login, register, logout, loadMe, hasPerm };
});
