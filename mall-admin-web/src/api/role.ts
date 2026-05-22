import { http } from '@/utils/request';
import type { RoleMenuAssignDTO, RoleSaveDTO, RoleVO } from '@/types/user';

export function listRoles() {
  return http<RoleVO[]>({ url: '/admin/roles', method: 'GET' });
}

export function saveRole(dto: RoleSaveDTO) {
  return http<number>({ url: '/admin/roles', method: 'POST', data: dto });
}

export function deleteRole(id: number) {
  return http<void>({ url: `/admin/roles/${id}`, method: 'DELETE' });
}

export function assignRoleMenus(dto: RoleMenuAssignDTO) {
  return http<void>({ url: '/admin/roles/menus', method: 'POST', data: dto });
}

export function roleMenuIds(id: number) {
  return http<number[]>({ url: `/admin/roles/${id}/menus`, method: 'GET' });
}
