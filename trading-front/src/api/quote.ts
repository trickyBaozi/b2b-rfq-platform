import request from '@/utils/request'
import type { ApiResponse, PageResult, QuoteListVO, QuoteDetailVO, QuoteDTO } from '@/types'

export function createQuoteForRfq(rfqId: number, data: QuoteDTO) {
  return request.post<ApiResponse<any>>(`/rfq/${rfqId}/quote`, data)
}

export function createProactiveQuote(data: QuoteDTO) {
  return request.post<ApiResponse<any>>('/quote/proactive', data)
}

export function getMyQuoteList(params: any) {
  return request.get<ApiResponse<PageResult<QuoteListVO>>>('/quote/my', { params })
}

export function getQuoteDetail(id: number) {
  return request.get<ApiResponse<QuoteDetailVO>>(`/quote/${id}`)
}

export function updateQuote(id: number, data: QuoteDTO) {
  return request.put<ApiResponse<null>>(`/quote/${id}`, data)
}

export function sendQuote(id: number) {
  return request.post<ApiResponse<null>>(`/quote/${id}/send`)
}

export function deleteQuote(id: number) {
  return request.delete<ApiResponse<null>>(`/quote/${id}`)
}

export function acceptQuote(id: number) {
  return request.post<ApiResponse<null>>(`/quote/${id}/accept`)
}

export function rejectQuote(id: number, reason?: string) {
  return request.post<ApiResponse<null>>(`/quote/${id}/reject`, { reason })
}
