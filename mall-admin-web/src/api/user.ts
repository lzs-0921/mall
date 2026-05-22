import { http } from '@/utils/request';
import type { LoginVO, UserDetailVO, UserLoginDTO } from '@/types/user';

export function login(dto: UserLoginDTO) {
  return http<LoginVO>({ url: '/users/login', method: 'POST', data: dto });
}

export function logout() {
  return http<void>({ url: '/users/logout', method: 'POST' });
}

export function getMe() {
  return http<UserDetailVO>({ url: '/users/me', method: 'GET' });
}
