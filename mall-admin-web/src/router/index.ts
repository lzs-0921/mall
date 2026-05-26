import { createRouter, createWebHistory } from 'vue-router';
import Dashboard from '@/views/Dashboard.vue';
import Login from '@/views/Login.vue';
import { useUserStore } from '@/stores/user';
import { getToken } from '@/utils/auth';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: Dashboard },
    { path: '/login', name: 'login', component: Login, meta: { public: true } },
    {
      path: '/system/roles',
      name: 'role-list',
      component: () => import('@/views/admin/RoleList.vue'),
      meta: { requireRole: 'ADMIN' }
    },
    {
      path: '/system/menus',
      name: 'menu-list',
      component: () => import('@/views/admin/MenuList.vue'),
      meta: { requireRole: 'ADMIN' }
    },
    {
      path: '/users/list',
      name: 'user-list',
      component: () => import('@/views/admin/UserList.vue'),
      meta: { requireRole: 'ADMIN' }
    }
  ]
});

router.beforeEach(async (to) => {
  if (to.meta.public) return true;
  if (!getToken()) return { name: 'login', query: { redirect: to.fullPath } };
  const userStore = useUserStore();
  if (!userStore.detail) {
    await userStore.loadMe();
  }
  if (!userStore.isLogin) {
    return { name: 'login', query: { redirect: to.fullPath } };
  }
  const requireRole = to.meta.requireRole as string | undefined;
  if (requireRole && !userStore.hasRole(requireRole)) {
    return { name: 'dashboard' };
  }
  return true;
});

export default router;
