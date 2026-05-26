import { defineStore } from 'pinia';
import { computed, ref } from 'vue';
import { getMe, login as loginApi, logout as logoutApi } from '@/api/user';
import type { UserDetailVO, UserLoginDTO } from '@/types/user';
import { clearToken, getToken, setToken } from '@/utils/auth';

export const useUserStore = defineStore('user', () => {
  const detail = ref<UserDetailVO | null>(null);
  const isLogin = computed(() => !!getToken() && !!detail.value);
  const roles = computed(() => detail.value?.roles ?? []);
  const perms = computed(() => detail.value?.perms ?? []);
  const menus = computed(() => detail.value?.menus ?? []);

  async function login(dto: UserLoginDTO) {
    const vo = await loginApi(dto);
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

  function hasRole(code: string): boolean {
    return roles.value.includes(code);
  }

  return { detail, isLogin, roles, perms, menus, login, logout, loadMe, hasPerm, hasRole };
});
