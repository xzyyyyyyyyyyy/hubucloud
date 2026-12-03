// 统一导出所有API模块
export * from './user';
export * from './announcement';
export * from './forum';
export * from './event';
export * from './job';
export * from './express';
export * from './lostfound';
export * from './market';
export * from './food';
export * from './common';

// 导出request工具
import service, { request } from '@/utils/request';
export { request };
export default service;
