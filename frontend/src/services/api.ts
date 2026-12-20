import axios from 'axios';
import type { SearchResult, Session } from '../types';

export const api = axios.create({ baseURL: '/api', timeout: 15000 });
let token: string | null = null;
let onUnauthorized: (() => void) | null = null;
export function setSessionToken(value: string | null) {
  token = value;
}
export function setUnauthorizedHandler(handler: (() => void) | null) {
  onUnauthorized = handler;
}
api.interceptors.request.use((config) => {
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (
      error.response?.status === 401 &&
      !error.config?.url?.startsWith('/auth/')
    )
      onUnauthorized?.();
    return Promise.reject(error);
  },
);
export async function login(username: string, password: string) {
  return (await api.post<Session>('/auth/login', { username, password })).data;
}
export async function search(
  q: string,
  category: string,
  page: number,
  hidden: boolean,
  signal: AbortSignal,
) {
  return (
    await api.get<SearchResult>(
      hidden ? '/products/hidden' : '/products/search',
      { params: { q, category, page, size: 20 }, signal },
    )
  ).data;
}
export async function setVisibility({
  id,
  active,
}: {
  id: string;
  active: boolean;
}) {
  await api.patch(`/products/${encodeURIComponent(id)}/visibility`, { active });
}
export function errorMessage(error: unknown): string {
  if (axios.isAxiosError(error))
    return typeof error.response?.data?.message === 'string'
      ? error.response.data.message
      : error.response?.status === 403
        ? 'You do not have permission to perform this action.'
        : 'Request failed. Please try again.';
  return 'Something went wrong. Please try again.';
}
