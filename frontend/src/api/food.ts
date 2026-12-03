import { request } from '@/utils/request';
import type { ApiResponse, PageRequest, PageResponse } from '@/types/api';

// 餐厅类型定义
export interface Restaurant {
  id: number;
  name: string;
  description?: string;
  category: string; // campusfood, drinks, mainfood, snacks, life, nightmarket, entertainment
  location: string;
  phone?: string;
  openingHours?: string;
  averagePrice?: number; // 人均消费（分）
  rating?: number; // 评分 0-5
  reviewCount?: number;
  images?: string; // JSON字符串存储图片数组
  tags?: string; // JSON字符串存储标签数组
  isRecommended?: boolean;
  blackCardBenefits?: string; // 黑卡权益描述
  status: number; // 0-停业 1-营业 2-维护中
  createTime?: string;
  updateTime?: string;
}

// 商铺评论类型定义
export interface RestaurantReview {
  id: number;
  restaurantId: number;
  userId: number;
  userName: string;
  userAvatar?: string;
  rating: number; // 评分 1-5
  averagePrice?: number; // 用户提供的人均价格
  comment?: string;
  reviewImages?: string; // JSON字符串存储图片数组
  createTime: string;
  isDeleted?: boolean;
}

// 菜品类型定义
export interface Dish {
  id: number;
  restaurantId: number;
  restaurantName: string;
  name: string;
  description?: string;
  category: string; // 主食、小菜、汤类、饮品、甜品
  price: number; // 价格（分）
  originalPrice?: number; // 原价（分）
  isRecommended: boolean;
  isSpicy: boolean;
  isVegetarian: boolean;
  images?: string[];
  tags?: string[];
  rating: number;
  orderCount: number; // 销量
  status: number; // 0-下架 1-在售 2-售罄
  createTime: string;
  updateTime?: string;
}

// 订单类型定义
export interface FoodOrder {
  id: number;
  userId: number;
  userName: string;
  restaurantId: number;
  restaurantName: string;
  items: {
    dishId: number;
    dishName: string;
    price: number;
    quantity: number;
  }[];
  totalAmount: number; // 总金额（分）
  deliveryFee: number; // 配送费（分）
  finalAmount: number; // 实付金额（分）
  deliveryAddress: string;
  contactPhone: string;
  orderTime: string;
  expectedDeliveryTime?: string;
  actualDeliveryTime?: string;
  status: number; // 0-待付款 1-已付款 2-制作中 3-配送中 4-已完成 5-已取消 6-已退款
  paymentMethod: string;
  paymentTime?: string;
  remark?: string;
}

// === 商铺管理API ===

// 获取餐厅列表（分页）
export function getRestaurantList(params: PageRequest & {
  category?: string;
  keyword?: string;
  location?: string;
  minPrice?: number;
  maxPrice?: number;
  sortBy?: string; // rating_desc, price_asc, distance_asc
}) {
  return request.get<ApiResponse<PageResponse<Restaurant>>>('/restaurant/list', { params });
}

// 获取餐厅详情
export function getRestaurantById(id: number) {
  return request.get<ApiResponse<Restaurant>>(`/restaurant/${id}`);
}

// 创建餐厅（管理员）
export function createRestaurant(data: Omit<Restaurant, 'id' | 'rating' | 'reviewCount' | 'createTime' | 'updateTime'>) {
  return request.post<ApiResponse<Restaurant>>('/restaurant', data);
}

// 更新餐厅信息（管理员）
export function updateRestaurant(data: Restaurant) {
  return request.put<ApiResponse<Restaurant>>('/restaurant', data);
}

// 删除餐厅（管理员）
export function deleteRestaurant(id: number) {
  return request.delete<ApiResponse>(`/restaurant/${id}`);
}

// 根据分类获取商铺
export function getRestaurantsByCategory(category: string, params?: PageRequest) {
  return request.get<ApiResponse<PageResponse<Restaurant>>>(`/restaurant/category/${category}`, { params });
}

// 搜索商铺
export function searchRestaurants(keyword: string, params?: PageRequest) {
  return request.get<ApiResponse<PageResponse<Restaurant>>>('/restaurant/search', { 
    params: { ...params, keyword } 
  });
}

// 获取推荐商铺（首页展示）
export function getRecommendRestaurants(limit = 6) {
  return request.get<ApiResponse<Restaurant[]>>('/restaurant/recommend', { 
    params: { limit } 
  });
}

// 切换推荐状态（管理员）
export function toggleRestaurantRecommended(id: number) {
  return request.post<ApiResponse>(`/restaurant/${id}/toggle-recommend`);
}

// 更新商铺状态（管理员）
export function updateRestaurantStatus(id: number, status: number) {
  return request.post<ApiResponse>(`/restaurant/${id}/status`, null, { params: { status } });
}

// 获取商铺统计数据（管理员）
export function getRestaurantStatistics() {
  return request.get<ApiResponse<any>>('/restaurant/statistics');
}

// === 商铺评论API ===

// 添加评论
export function addRestaurantReview(data: Omit<RestaurantReview, 'id' | 'userName' | 'userAvatar' | 'createTime' | 'isDeleted'>) {
  return request.post<ApiResponse<RestaurantReview>>('/restaurant/review', data);
}

// 获取商铺评论
export function getRestaurantReviews(restaurantId: number, params?: PageRequest) {
  return request.get<ApiResponse<PageResponse<RestaurantReview>>>(`/restaurant/${restaurantId}/reviews`, { params });
}

// 删除评论（管理员）
export function deleteRestaurantReview(reviewId: number) {
  return request.delete<ApiResponse>(`/restaurant/review/${reviewId}`);
}

// === 菜品相关API（保持原有的） ===

// 获取菜品详情
export function getDishById(id: number) {
  return request.get<ApiResponse<Dish>>(`/dish/${id}`);
}

// 获取餐厅的菜品列表
export function getDishesByRestaurant(restaurantId: number) {
  return request.get<ApiResponse<Dish[]>>(`/dish/byRestaurant/${restaurantId}`);
}

// 创建菜品
export function createDish(data: Omit<Dish, 'id' | 'rating' | 'orderCount' | 'createTime' | 'updateTime'>) {
  return request.post<ApiResponse<Dish>>('/dish', data);
}

// 更新菜品信息
export function updateDish(data: Dish) {
  return request.put<ApiResponse<Dish>>('/dish', data);
}

// 删除菜品
export function deleteDish(id: number) {
  return request.delete<ApiResponse>(`/dish/${id}`);
}

// === 订单相关API（保持原有的） ===

// 创建订单
export function createFoodOrder(data: {
  restaurantId: number;
  items: { dishId: number; quantity: number }[];
  deliveryAddress: string;
  contactPhone: string;
  remark?: string;
}) {
  return request.post<ApiResponse<FoodOrder>>('/food/order', data);
}

// 获取用户订单列表
export function getUserFoodOrders(userId: number, status?: number) {
  return request.get<ApiResponse<FoodOrder[]>>('/food/order/byUser', { 
    params: { userId, status }
  });
}

// 获取订单详情
export function getFoodOrderById(id: number) {
  return request.get<ApiResponse<FoodOrder>>(`/food/order/${id}`);
}

// 取消订单
export function cancelFoodOrder(id: number) {
  return request.post<ApiResponse>(`/food/order/cancel/${id}`);
}

// 获取热门菜品
export function getHotDishes(limit = 10) {
  return request.get<ApiResponse<Dish[]>>('/dish/hot', { 
    params: { limit } 
  });
}

// === 工具函数 ===

// 分类映射
export const RESTAURANT_CATEGORIES = {
  campusfood: '校园美食',
  drinks: '饮品茶点',
  mainfood: '主食餐厅',
  snacks: '零食小食',
  life: '生活服务',
  nightmarket: '夜市小摊',
  entertainment: '娱乐休闲'
};

// 状态映射
export const RESTAURANT_STATUS = {
  0: '停业',
  1: '营业',
  2: '维护中'
};
