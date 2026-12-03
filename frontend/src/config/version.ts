/**
 * 应用版本信息配置
 */
export const VERSION_INFO = {
  // 应用版本
  version: '1.1.0',
  
  // 应用名称
  name: '湖大萧云',
  
  // 构建时间（将在构建时自动更新）
  buildTime: new Date().toISOString(),
  
  // 环境信息
  environment: import.meta.env.MODE,
  
  // 版本描述
  description: '湖北大学校园服务平台',
  
  // 功能版本说明
  features: [
    '校内兼职服务',
    '萧云黑卡权益',
    '失物招领平台',
    '餐饮推荐服务',
    '校园活动信息',
    'PWA 离线支持',
    '驾校服务指南'
  ],
  
  // 更新日志（v1.1.0新增内容）
  changelog: {
    'v1.1.0': [
      '新增驾校路线指引视频功能',
      '优化PWA安装体验',
      '修复按钮颜色在不同环境下的一致性问题',
      '改进视频播放兼容性',
      '增强错误处理和用户提示',
      '优化移动端响应式设计'
    ],
    'v1.0.0': [
      '初始版本发布',
      '基础功能模块实现',
      '用户认证系统',
      '数据管理功能'
    ]
  }
}

// 获取版本信息的工具函数
export const getVersionInfo = () => {
  return {
    ...VERSION_INFO,
    fullVersion: `${VERSION_INFO.name} v${VERSION_INFO.version}`,
    userAgent: navigator.userAgent,
    timestamp: Date.now()
  }
}

// 在控制台打印版本信息（用于调试）
export const printVersionInfo = () => {
  const info = getVersionInfo()
  console.group(`%c${info.fullVersion}`, 'color: #007750; font-weight: bold; font-size: 16px;')
  console.log('🚀 环境:', info.environment)
  console.log('⏰ 构建时间:', info.buildTime)
  console.log('📱 用户代理:', info.userAgent)
  console.log('✨ 新功能:', info.changelog['v1.1.0'])
  console.groupEnd()
}
