import axios, { type AxiosInstance, type AxiosRequestConfig } from 'axios';
import { ElMessage } from 'element-plus';
import { clearToken, getToken } from './auth';
import type { Result } from '@/types/api';

const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE,
  timeout: 15000
});

request.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.set('satoken', token);
  }
  return config;
});

request.interceptors.response.use(
  (response) => {
    const body = response.data as Result<unknown>;
    if (body.code === 0) {
      return response;
    }
    if (body.code === 40100) {
      clearToken();
      ElMessage.error('请登录');
      window.location.href = '/login';
      return Promise.reject(body);
    }
    if (body.code === 40300) {
      ElMessage.error('无权限');
      return Promise.reject(body);
    }
    ElMessage.error(body.message || '请求失败');
    return Promise.reject(body);
  },
  (error) => {
    ElMessage.error(error.message || '网络异常');
    return Promise.reject(error);
  }
);

export async function http<T>(config: AxiosRequestConfig): Promise<T> {
  const res = await request.request<Result<T>>(config);
  return res.data.data;
}

export default request;
