// 导出所有类型定义
export * from './api'
export * from './user'

// 通用工具类型
export type Nullable<T> = T | null
export type Optional<T> = T | undefined
export type Recordable<T = unknown> = Record<string, T>

// 事件处理函数类型
export type EventHandler<T = Event> = (event: T) => void

// 分页相关类型
export interface PaginationConfig {
  current: number
  pageSize: number
  total: number
  showSizeChanger?: boolean
  showQuickJumper?: boolean
  showTotal?: boolean
}

// 表单验证规则类型
export interface FormRule {
  required?: boolean
  message?: string
  trigger?: string | string[]
  validator?: (rule: FormRule, value: unknown, callback: (error?: Error) => void) => void
}

// 选择器选项类型
export interface SelectOption {
  label: string
  value: string | number
  disabled?: boolean
  children?: SelectOption[]
}

// 菜单项类型
export interface MenuItem {
  key: string
  label: string
  icon?: string
  path?: string
  children?: MenuItem[]
  disabled?: boolean
}
