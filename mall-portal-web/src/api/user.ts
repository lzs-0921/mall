import { http } from '@/utils/request';
import type {
  LoginVO,
  UserDetailVO,
  UserLoginDTO,
  UserPasswordDTO,
  UserRegisterDTO,
  UserUpdateDTO
} from '@/types/user';

export function register(dto: UserRegisterDTO) {
  return http<LoginVO>({ url: '/users/register', method: 'POST', data: dto });
}

export function login(dto: UserLoginDTO) {
  return http<LoginVO>({ url: '/users/login', method: 'POST', data: dto });
}

export function logout() {
  return http<void>({ url: '/users/logout', method: 'POST' });
}

export function getMe() {
  return http<UserDetailVO>({ url: '/users/me', method: 'GET' });
}

export function updateProfile(dto: UserUpdateDTO) {
  return http<void>({ url: '/users/me', method: 'PUT', data: dto });
}

export function changePassword(dto: UserPasswordDTO) {
  return http<void>({ url: '/users/me/password', method: 'PUT', data: dto });
}
