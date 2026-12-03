import { request } from '@/utils/request';
import type { ApiResponse } from '@/types/api';

// 帖子类型定义（匹配后端Post实体）
export interface Post {
  id: number;
  title: string;
  content: string;
  summary?: string;
  userId: number;
  categoryId?: number;
  viewCount: number;
  likeCount: number;
  commentCount: number;
  status: number;
  createTime?: string;
  createdAt: string;
  updatedAt?: string;
  deleted: number;
  // 前端扩展字段
  authorName?: string;
  authorAvatar?: string;
  category?: string;
  tags?: string[];
  images?: string[];
  isAnonymous?: boolean;
  isTop?: boolean;
  isLiked?: boolean;
}

// 评论类型定义
export interface PostComment {
  id: number;
  postId: number;
  content: string;
  authorId: number;
  authorName: string;
  authorAvatar?: string;
  publishTime: string;
  parentId?: number; // 父评论ID，用于回复
  replyTo?: {
    id: number;
    authorName: string;
  };
  likeCount: number;
  isAnonymous: boolean;
}

// 发布帖子
export function publishPost(data: {
  title: string;
  content: string;
  summary?: string;
  categoryId?: number;
  tags?: string[];
  images?: string[];
  isAnonymous?: boolean;
}) {
  return request.post<Post>('/post/publish', data);
}

// 获取帖子列表（分页）- 匹配后端API
export function getPostList(params: {
  page: number;
  size: number;
  category?: string;
  keyword?: string;
  userId?: number;
}) {
  // 后端目前只支持基础分页，category和keyword参数暂时忽略
  return request.get<{
    content: Post[];
    totalElements: number;
    totalPages: number;
    size: number;
    number: number;
    first: boolean;
    last: boolean;
  }>('/post/list', { 
    params: { 
      page: params.page, 
      size: params.size 
    } 
  });
}

// 获取帖子详情
export function getPostById(id: number) {
  return request.get<Post>(`/post/${id}`);
}

// 获取用户发布的帖子
export function getUserPosts(userId: number) {
  return request.get<Post[]>(`/post/byUser/${userId}`);
}

// 删除帖子
export function deletePost(id: number) {
  return request.delete<void>(`/post/${id}`);
}

// 点赞帖子
export function likePost(postId: number, userId: number) {
  return request.post<void>('/post/like', null, { 
    params: { postId, userId } 
  });
}

// 取消点赞
export function unlikePost(postId: number, userId: number) {
  return request.post<void>('/post/unlike', null, { 
    params: { postId, userId } 
  });
}

// 获取帖子点赞数
export function getPostLikeCount(postId: number) {
  return request.get<number>(`/post/likeCount/${postId}`);
}

// 发表评论
export function addComment(data: {
  postId: number;
  content: string;
  parentId?: number;
  isAnonymous?: boolean;
}) {
  return request.post<ApiResponse<PostComment>>('/post/comment', data);
}

// 获取帖子评论列表
export function getPostComments(postId: number) {
  return request.get<ApiResponse<PostComment[]>>(`/post/comment/byPost/${postId}`);
}
