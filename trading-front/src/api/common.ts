import request from '@/utils/request'
import type { ApiResponse, CompanyInfo, ProductInfo, DictItem } from '@/types'

export function getProductList(keyword?: string) {
  return request.get<ApiResponse<ProductInfo[]>>('/product/list', { params: { keyword } })
}

export function getCompanyList(userType?: string, keyword?: string) {
  return request.get<ApiResponse<CompanyInfo[]>>('/company/list', { params: { userType, keyword } })
}

export function getSupplierUsers(keyword?: string) {
  return request.get<ApiResponse<any[]>>('/user/suppliers', { params: { keyword } })
}

export function getBuyerUsers(keyword?: string) {
  return request.get<ApiResponse<any[]>>('/user/buyers', { params: { keyword } })
}

export function getEnumDict() {
  return request.get<ApiResponse<Record<string, DictItem[]>>>('/common/enums')
}
