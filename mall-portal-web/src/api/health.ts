import { http } from '@/utils/request';

export interface HealthVO {
  status: string;
  service: string;
  timestamp: number;
}

export function getHealth(): Promise<HealthVO> {
  return http<HealthVO>({ url: '/health', method: 'GET' });
}
