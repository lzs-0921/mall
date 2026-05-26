import { http } from '@/utils/request';
import type { MenuSaveDTO, MenuVO } from '@/types/user';

export function menuTree() {
  return http<MenuVO[]>({ url: '/admin/menus/tree', method: 'GET' });
}

export function saveMenu(dto: MenuSaveDTO) {
  return http<number>({ url: '/admin/menus', method: 'POST', data: dto });
}

export function deleteMenu(id: number) {
  return http<void>({ url: `/admin/menus/${id}`, method: 'DELETE' });
}
