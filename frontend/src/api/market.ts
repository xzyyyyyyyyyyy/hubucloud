import { request } from '@/utils/request';
import type { ApiResponse, PageRequest, SpringPageResponse } from '@/types/api';

// 跳蚤市场商品类型定义
export interface FleaItem {
  id: number;
  sellerId: number;
  sellerName: string;
  sellerPhone: string;
  sellerAvatar?: string;
  title: string;
  description: string;
  category: string; // 分类：电子产品、书籍、生活用品、服装鞋帽、运动用品、其他
  originalPrice: number; // 原价（分）
  currentPrice: number; // 现价（分）
  condition: string; // 成色：全新、九成新、八成新、七成新、六成新及以下
  location: string; // 交易地点
  contactInfo: string;
  publishTime: string;
  updateTime?: string;
  status: number; // 0-下架 1-在售 2-已预定 3-已售出
  viewCount: number;
  likeCount: number;
  commentCount: number;
  images: string[];
  tags?: string[];
  isNegotiable: boolean; // 是否可议价
  deliveryMethod: string[]; // 交易方式：面交、邮寄、校内配送
}

// 交易记录
export interface FleaTrade {
  id: number;
  itemId: number;
  itemTitle: string;
  sellerId: number;
  sellerName: string;
  buyerId: number;
  buyerName: string;
  tradePrice: number; // 成交价格（分）
  tradeTime: string;
  tradeLocation?: string;
  deliveryMethod: string;
  status: number; // 0-待确认 1-进行中 2-已完成 3-已取消
  remark?: string;
}

// 发布商品
export function publishFleaItem(data: {
  title: string;
  description: string;
  category: string;
  originalPrice: number;
  currentPrice: number;
  condition: string;
  location: string;
  contactInfo: string;
  images: string[];
  tags?: string[];
  isNegotiable?: boolean;
  deliveryMethod: string[];
}) {
  return request.post<ApiResponse<FleaItem>>('/flea/publish', data);
}

// 更新商品信息
export function updateFleaItem(data: FleaItem) {
  return request.put<ApiResponse<FleaItem>>('/flea/update', data);
}

// 删除商品
export function deleteFleaItem(id: number) {
  return request.delete<ApiResponse>(`/flea/${id}`);
}

// 获取商品列表（分页）
export function getFleaItemList(params: PageRequest & {
  category?: string;
  keyword?: string;
  minPrice?: number;
  maxPrice?: number;
  condition?: string;
  location?: string;
  sortBy?: string; // price_asc, price_desc, time_desc
}) {
  // 后端直接返回Spring Page格式，不是包装在ApiResponse中
  return request.get<SpringPageResponse<FleaItem>>('/flea/list', { params });
}

// 获取商品详情
export function getFleaItemById(id: number) {
  return request.get<ApiResponse<FleaItem>>(`/flea/${id}`);
}

// 根据状态获取商品列表
export function getFleaItemsByStatus(status: number) {
  // 后端直接返回List<FleaItem>，不是包装在ApiResponse中
  return request.get<FleaItem[]>(`/flea/byStatus/${status}`);
}

// 获取卖家的商品列表
export function getFleaItemsBySeller(sellerId: number) {
  return request.get<ApiResponse<FleaItem[]>>(`/flea/bySeller/${sellerId}`);
}

// 购买商品（创建交易）
export function tradeFleaItem(itemId: number, buyerId: number) {
  return request.post<ApiResponse<FleaTrade>>('/flea/trade', { itemId, buyerId });
}

// 获取买家的交易记录
export function getTradesByBuyer(buyerId: number) {
  return request.get<ApiResponse<FleaTrade[]>>(`/flea/trade/byBuyer/${buyerId}`);
}

// 获取卖家的交易记录
export function getTradesBySeller(sellerId: number) {
  return request.get<ApiResponse<FleaTrade[]>>(`/flea/trade/bySeller/${sellerId}`);
}

// 获取商品的交易记录
export function getTradesByItem(itemId: number) {
  return request.get<ApiResponse<FleaTrade[]>>(`/flea/trade/byItem/${itemId}`);
}

// 获取热门商品（首页展示）
export function getHotFleaItems(limit = 8) {
  return request.get<ApiResponse<FleaItem[]>>('/flea/hot', { 
    params: { limit } 
  });
}

// 获取推荐商品
export function getRecommendFleaItems(userId?: number, limit = 10) {
  return request.get<ApiResponse<FleaItem[]>>('/api/flea/recommend', { 
    params: { userId, limit } 
  });
}

// 收藏商品
export function likeFleaItem(itemId: number, userId: number) {
  return request.post<ApiResponse>('/api/flea/like', { itemId, userId });
}

// 取消收藏
export function unlikeFleaItem(itemId: number, userId: number) {
  return request.post<ApiResponse>('/api/flea/unlike', { itemId, userId });
}
