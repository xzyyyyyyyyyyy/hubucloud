import { request } from '@/utils/request';
import type { ApiResponse, PageRequest, PageResponse } from '@/types/api';

// 快递订单类型定义 - 匹配后端ExpressOrder实体
export interface ExpressOrder {
  id: number;
  pickupAddress: string;
  deliveryAddress: string;
  contact: string;
  remark?: string;
  status: number; // 0-待接单 1-已接单 2-已完成 3-已取消
  publisherId: number;
  takerId?: number;
  publishTime: string;
  finishTime?: string;
}

// 发布快递代拿订单 - 匹配后端字段
export function publishExpressOrder(data: {
  pickupAddress: string;
  deliveryAddress: string;
  contact: string;
  remark?: string;
  status?: number;
  publisherId: number;
}) {
  return request.post<ApiResponse<ExpressOrder>>('/express/publish', data);
}

// 接单
export function takeExpressOrder(orderId: number, takerId: number) {
  return request.post<ApiResponse<ExpressOrder>>('/express/take', null, { 
    params: { orderId, takerId } 
  });
}

// 完成订单
export function finishExpressOrder(orderId: number) {
  return request.post<ApiResponse<ExpressOrder>>('/express/finish', null, { 
    params: { orderId } 
  });
}

// 取消订单
export function cancelExpressOrder(orderId: number) {
  return request.post<ApiResponse<ExpressOrder>>('/express/cancel', null, { 
    params: { orderId } 
  });
}

// 获取快递订单列表（分页）
export function getExpressOrderList(params: PageRequest & {
  status?: number;
  urgentLevel?: number;
  pickupLocation?: string;
  deliveryLocation?: string;
  keyword?: string;
}) {
  return request.get<ApiResponse<PageResponse<ExpressOrder>>>('/express/list', { params });
}

// 根据状态获取订单列表
export function getExpressOrdersByStatus(status: number) {
  return request.get<ApiResponse<ExpressOrder[]>>(`/express/byStatus/${status}`);
}

// 获取发布者的订单
export function getExpressOrdersByPublisher(publisherId: number) {
  return request.get<ApiResponse<ExpressOrder[]>>(`/express/byPublisher/${publisherId}`);
}

// 获取接单者的订单
export function getExpressOrdersByTaker(takerId: number) {
  return request.get<ApiResponse<ExpressOrder[]>>(`/express/byTaker/${takerId}`);
}

// 获取订单详情
export function getExpressOrderById(id: number) {
  return request.get<ApiResponse<ExpressOrder>>(`/express/${id}`);
}

// 获取实时订单（首页展示最新的代拿需求）
export function getLatestExpressOrders(limit = 10) {
  return request.get<ApiResponse<ExpressOrder[]>>('/express/latest', { 
    params: { limit } 
  });
}
