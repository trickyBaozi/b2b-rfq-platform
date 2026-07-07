import request from '@/utils/request'
import type { ApiResponse, PageResult, RfqListVO, RfqDetailVO, RfqRequestDTO, QuoteListVO } from '@/types'

export function createRfq(data: RfqRequestDTO) {
  return request.post<ApiResponse<any>>('/rfq', data)
}

export function updateRfq(id: number, data: RfqRequestDTO) {
  return request.put<ApiResponse<null>>(`/rfq/${id}`, data)
}

export function getMyRfqList(params: any) {
  return request.get<ApiResponse<PageResult<RfqListVO>>>('/rfq/my', { params })
}

export function getReceivedRfqList(params: any) {
  return request.get<ApiResponse<PageResult<RfqListVO>>>('/rfq/received', { params })
}

export function getRfqDetail(id: number) {
  return request.get<ApiResponse<RfqDetailVO>>(`/rfq/${id}`)
}

export function sendRfq(id: number) {
  return request.post<ApiResponse<null>>(`/rfq/${id}/send`)
}

export function cancelRfq(id: number, reason?: string) {
  return request.post<ApiResponse<null>>(`/rfq/${id}/cancel`, { reason })
}

export function deleteRfq(id: number) {
  return request.delete<ApiResponse<null>>(`/rfq/${id}`)
}

export function getQuotesForRfq(rfqId: number) {
  return request.get<ApiResponse<QuoteListVO[]>>(`/rfq/${rfqId}/quotes`)
}
