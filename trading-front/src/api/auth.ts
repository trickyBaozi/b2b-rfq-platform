import request from '@/utils/request'
import type { ApiResponse, LoginRequest, LoginVO, UserInfo } from '@/types'

export function login(data: LoginRequest) {
  return request.post<ApiResponse<LoginVO>>('/auth/login', data)
}

export function register(data: any) {
  return request.post<ApiResponse<null>>('/auth/register', data)
}

export function getCurrentUser() {
  return request.get<ApiResponse<UserInfo>>('/auth/me')
}
