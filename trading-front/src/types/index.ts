// ============ Common Types ============
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
}

// ============ Auth ============
export interface LoginRequest {
  username: string
  password: string
}

export interface UserInfo {
  id: number
  username: string
  realName: string
  userType: 'BUYER' | 'SELLER'
  companyId: number
  companyName: string
}

export interface LoginVO {
  token: string
  tokenType: string
  expiresIn: number
  userInfo: UserInfo
}

// ============ Enums ============
export interface DictItem {
  code: string
  name: string
}

// ============ RFQ ============
export interface RfqListVO {
  id: number
  rfqNo: string
  title: string
  productName: string
  quantity: number
  unit: string
  pricingMethod: string
  pricingMethodName: string
  status: string
  statusName: string
  quoteCount: number
  viewed?: boolean
  viewedTime?: string
  createdTime: string
}

export interface RfqDetailVO {
  id: number
  rfqNo: string
  title: string
  buyerCompanyName: string
  buyerContactName: string
  buyerContactPhone: string
  productId: number
  productName: string
  productCode: string
  specification: string
  quantity: number
  unit: string
  pricingMethod: string
  pricingMethodName: string
  referenceMarket: string
  settlementMethod: string
  settlementMethodName: string
  paymentMethod: string
  paymentMethodName: string
  deliveryProvince: string
  deliveryCity: string
  deliveryDistrict: string
  deliveryAddress: string
  deliveryDeadline: string
  validUntil: string
  description: string
  status: string
  statusName: string
  recipients: RecipientVO[]
  attachments: AttachmentVO[]
  quotes: QuoteInRfqVO[]
  createdTime: string
  updatedTime: string
}

export interface RecipientVO {
  supplierId: number
  supplierCompanyName: string
  viewed: boolean
  viewedTime: string
}

export interface QuoteInRfqVO {
  id: number
  quoteNo: string
  supplierCompanyName: string
  unitPrice: number
  totalPrice: number
  status: string
  createdTime: string
}

export interface RfqRequestDTO {
  title: string
  productId: number
  quantity: number
  unit: string
  pricingMethod: string
  referenceMarket?: string
  settlementMethod?: string
  paymentMethod?: string
  deliveryProvince?: string
  deliveryCity?: string
  deliveryDistrict?: string
  deliveryAddress?: string
  deliveryDeadline?: string
  validUntil: string
  description?: string
  supplierIds: number[]
  attachmentIds?: number[]
}

// ============ Quote ============
export interface QuoteListVO {
  id: number
  quoteNo: string
  quoteType: string
  quoteTypeName: string
  rfqId: number
  rfqTitle: string
  supplierCompanyName: string
  buyerCompanyName: string
  productName: string
  quantity: number
  unit: string
  unitPrice: number
  totalPrice: number
  pricingMethod: string
  pricingMethodName: string
  settlementMethod: string
  settlementMethodName: string
  paymentMethod: string
  paymentMethodName: string
  deliveryTime: string
  validUntil: string
  status: string
  statusName: string
  createdTime: string
}

export interface QuoteDetailVO {
  id: number
  quoteNo: string
  quoteType: string
  quoteTypeName: string
  rfqId: number
  rfqTitle: string
  supplierCompanyName: string
  supplierContactName: string
  supplierContactPhone: string
  buyerCompanyName: string
  productId: number
  productName: string
  productCode: string
  specification: string
  quantity: number
  unit: string
  unitPrice: number
  totalPrice: number
  pricingMethod: string
  pricingMethodName: string
  premiumDiscount: number
  referenceMarket: string
  referencePrice: number
  settlementMethod: string
  settlementMethodName: string
  paymentMethod: string
  paymentMethodName: string
  deliveryTime: string
  validUntil: string
  description: string
  status: string
  statusName: string
  acceptTime: string
  rejectTime: string
  rejectReason: string
  attachments: AttachmentVO[]
  createdTime: string
  updatedTime: string
}

export interface QuoteDTO {
  rfqId?: number
  buyerId?: number
  productId: number
  quantity: number
  unit: string
  unitPrice: number
  pricingMethod: string
  premiumDiscount?: number
  referenceMarket?: string
  referencePrice?: number
  settlementMethod?: string
  paymentMethod?: string
  deliveryTime?: string
  validUntil: string
  description?: string
  attachmentIds?: number[]
}

// ============ Common ============
export interface AttachmentVO {
  id: number
  fileName: string
  filePath: string
  fileSize: number
  fileType: string
}

export interface CompanyInfo {
  id: number
  companyName: string
  shortName: string
}

export interface ProductInfo {
  id: number
  productCode: string
  productName: string
  category: string
  specification: string
  unit: string
  brand: string
}
