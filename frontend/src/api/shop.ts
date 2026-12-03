import { request } from '@/utils/request'

export interface Shop {
  id: number
  name: string
  category: string
  description: string
  detailedDescription?: string
  mainImage?: string
  address: string
  phone?: string
  avgPrice: number
  businessHours?: string
  businessStatus: number
  avgRating: number
  totalReviews: number
  monthlySales: number
  deliveryAvailable: boolean
  deliveryFee?: number
  minOrder?: number
  tags?: string
  latitude?: number
  longitude?: number
  status: number
  createdAt: string
  updatedAt: string
}

export interface ShopImage {
  id: number
  shopId: number
  imageUrl: string
  imageType: string
  title?: string
  description?: string
  sortOrder: number
  createdAt: string
}

export interface ShopQueryParams {
  category?: string
  page?: number
  size?: number
  keyword?: string
  minPrice?: number
  maxPrice?: number
  minRating?: number
}

export interface ShopListResponse {
  shops: Shop[]
  total: number
  page: number
  size: number
  totalPages: number
}

export const shopApi = {
  // 获取商铺列表
  getShops(params: ShopQueryParams): Promise<{ data: ShopListResponse }> {
    return request.get('/shops', { params })
  },

  // 搜索商铺
  searchShops(params: ShopQueryParams): Promise<{ data: ShopListResponse }> {
    return request.get('/shops/search', { params })
  },

  // 按价格范围查询
  getShopsByPriceRange(params: ShopQueryParams): Promise<{ data: ShopListResponse }> {
    return request.get('/shops/price-range', { params })
  },

  // 按评分查询
  getShopsByRating(params: ShopQueryParams): Promise<{ data: ShopListResponse }> {
    return request.get('/shops/rating', { params })
  },

  // 获取热门商铺
  getHotShops(params: ShopQueryParams): Promise<{ data: ShopListResponse }> {
    return request.get('/shops/hot', { params })
  },

  // 获取推荐商铺
  getRecommendedShops(params: ShopQueryParams): Promise<{ data: ShopListResponse }> {
    return request.get('/shops/recommended', { params })
  },

  // 获取商铺详情
  getShopById(id: number): Promise<{ data: Shop }> {
    return request.get(`/shops/${id}`)
  },

  // 创建商铺
  createShop(shop: Partial<Shop>): Promise<{ data: Shop }> {
    return request.post('/shops', shop)
  },

  // 更新商铺
  updateShop(id: number, shop: Partial<Shop>): Promise<{ data: Shop }> {
    return request.put(`/shops/${id}`, shop)
  },

  // 删除商铺
  deleteShop(id: number): Promise<{ data: { message: string } }> {
    return request.delete(`/shops/${id}`)
  },

  // 上传商铺图片
  uploadShopImage(
    shopId: number,
    file: File,
    imageType: string,
    title?: string,
    description?: string
  ): Promise<{ data: ShopImage }> {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('imageType', imageType)
    if (title) formData.append('title', title)
    if (description) formData.append('description', description)

    return request.post(`/shops/${shopId}/images`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 获取商铺图片
  getShopImages(shopId: number): Promise<{ data: ShopImage[] }> {
    return request.get(`/shops/${shopId}/images`)
  },

  // 删除商铺图片
  deleteShopImage(imageId: number): Promise<{ data: { message: string } }> {
    return request.delete(`/shops/images/${imageId}`)
  },

  // 更新图片排序
  updateImageSort(imageId: number, sortOrder: number): Promise<{ data: { message: string } }> {
    return request.put(`/shops/images/${imageId}/sort`, null, {
      params: { sortOrder }
    })
  },

  // 获取分类统计
  getCategoryStats(): Promise<{ data: Array<[string, number]> }> {
    return request.get('/shops/stats/categories')
  }
}
