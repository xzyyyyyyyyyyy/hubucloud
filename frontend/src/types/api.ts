// 分页请求参数
export interface PageRequest {
  current: number
  size: number
  keyword?: string
  sortBy?: string
  sortOrder?: 'asc' | 'desc'
}

// 分页响应
export interface PageResponse<T> {
  records: T[]
  total: number
  current: number
  size: number
  pages: number
}

// Spring Data Page 响应格式
export interface SpringPageResponse<T> {
  content: T[]
  pageable: {
    sort: {
      empty: boolean
      sorted: boolean
      unsorted: boolean
    }
    offset: number
    pageSize: number
    pageNumber: number
    paged: boolean
    unpaged: boolean
  }
  totalElements: number
  totalPages: number
  last: boolean
  size: number
  number: number
  sort: {
    empty: boolean
    sorted: boolean
    unsorted: boolean
  }
  first: boolean
  numberOfElements: number
  empty: boolean
}

// 通用响应
export interface ApiResponse<T = Record<string, unknown>> {
  code: number
  message: string
  data: T
  timestamp: number
}

// 文件上传响应
export interface UploadResponse {
  url: string
  filename: string
  size: number
  type: string
}

// 通用的请求参数类型
export interface BaseRequest {
  [key: string]: unknown
}

// 通用的响应数据类型
export interface BaseResponse {
  [key: string]: unknown
}
