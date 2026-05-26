import { http } from '@/utils/request';
import type { PageVO, UserQueryDTO, UserRoleAssignDTO, UserVO } from '@/types/user';

export function pageUsers(params: UserQueryDTO) {
  return http<PageVO<UserVO>>({ url: '/admin/users', method: 'GET', params });
}

export function changeUserStatus(id: number, status: number) {
  return http<void>({ url: `/admin/users/${id}/status`, method: 'PATCH', params: { status } });
}

export function assignUserRoles(dto: UserRoleAssignDTO) {
  return http<void>({ url: '/admin/users/roles', method: 'POST', data: dto });
}
