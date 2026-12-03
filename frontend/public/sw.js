// Service Worker for 湖大萧云 PWA
const CACHE_NAME = 'hubu-cloud-v1.1.0' // 更新版本号强制清除旧缓存
const STATIC_CACHE_URLS = [
  '/',
  '/index.html',
  '/manifest.webmanifest',
  '/logo.png',
  '/card1.png',
  '/card2.jpg'
]

// API 路径模式 - 这些请求不会被缓存
const API_PATTERNS = [
  /\/api\//,
  /\/api$/
]

// 安装事件 - 缓存核心资源
self.addEventListener('install', (event) => {
  console.log('Service Worker 安装中...')
  
  event.waitUntil(
    caches.open(CACHE_NAME)
      .then((cache) => {
        console.log('缓存核心资源')
        return cache.addAll(STATIC_CACHE_URLS)
      })
      .then(() => {
        // 强制激活新的Service Worker
        return self.skipWaiting()
      })
  )
})

// 激活事件 - 清理旧缓存
self.addEventListener('activate', (event) => {
  console.log('Service Worker 激活中...')
  
  event.waitUntil(
    caches.keys()
      .then((cacheNames) => {
        return Promise.all(
          cacheNames.map((cacheName) => {
            if (cacheName !== CACHE_NAME) {
              console.log('删除旧缓存:', cacheName)
              return caches.delete(cacheName)
            }
          })
        )
      })
      .then(() => {
        // 立即控制所有页面
        return self.clients.claim()
      })
  )
})

// 拦截网络请求
self.addEventListener('fetch', (event) => {
  const request = event.request
  const url = new URL(request.url)
  
  // 只处理同源请求
  if (url.origin !== location.origin) {
    return
  }
  
  // 检查是否是 API 请求
  const isApiRequest = API_PATTERNS.some(pattern => pattern.test(url.pathname))
  
  // API 请求始终使用网络优先，不缓存
  if (isApiRequest) {
    event.respondWith(
      fetch(request.clone()).catch(() => {
        // API 请求失败时不返回缓存，让前端处理错误
        return new Response(
          JSON.stringify({ code: -1, message: '网络连接失败，请检查网络设置' }),
          { 
            status: 503, 
            statusText: 'Service Unavailable',
            headers: { 'Content-Type': 'application/json' }
          }
        )
      })
    )
    return
  }
  
  // 对于导航请求（页面），使用网络优先策略
  if (request.mode === 'navigate') {
    event.respondWith(
      fetch(request)
        .catch(() => {
          // 网络失败时返回缓存的首页
          return caches.match('/')
        })
    )
    return
  }
  
  // 对于静态资源，使用缓存优先策略
  if (request.method === 'GET') {
    event.respondWith(
      caches.match(request)
        .then((cachedResponse) => {
          if (cachedResponse) {
            return cachedResponse
          }
          
          // 缓存中没有，从网络获取
          return fetch(request)
            .then((response) => {
              // 检查是否是有效响应
              if (!response || response.status !== 200 || response.type !== 'basic') {
                return response
              }
              
              // 克隆响应，因为响应是一次性的
              const responseToCache = response.clone()
              
              // 将新资源添加到缓存
              caches.open(CACHE_NAME)
                .then((cache) => {
                  cache.put(request, responseToCache)
                })
              
              return response
            })
        })
    )
  }
})

// 处理后台同步（可选）
self.addEventListener('sync', (event) => {
  console.log('后台同步:', event.tag)
})

// 处理推送通知（可选）
self.addEventListener('push', (event) => {
  console.log('收到推送消息:', event.data?.text())
  
  const options = {
    body: event.data?.text() || '您有新消息',
    icon: '/logo.png',
    badge: '/logo.png',
    vibrate: [200, 100, 200],
    data: {
      url: '/'
    },
    actions: [
      {
        action: 'open',
        title: '查看',
        icon: '/logo.png'
      },
      {
        action: 'close',
        title: '关闭'
      }
    ]
  }
  
  event.waitUntil(
    self.registration.showNotification('湖大萧云', options)
  )
})

// 处理通知点击
self.addEventListener('notificationclick', (event) => {
  console.log('通知被点击:', event.action)
  
  event.notification.close()
  
  if (event.action === 'open') {
    event.waitUntil(
      clients.openWindow(event.notification.data?.url || '/')
    )
  }
})

// 错误处理
self.addEventListener('error', (event) => {
  console.error('Service Worker错误:', event.error)
})
