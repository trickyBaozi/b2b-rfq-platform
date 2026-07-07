import request from '@/utils/request'
import type { ApiResponse, AttachmentVO } from '@/types'

export function uploadFile(file: File, businessType = 'RFQ') {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('businessType', businessType)
  return request.post<ApiResponse<AttachmentVO>>('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
