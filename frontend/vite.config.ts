import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueJsx from '@vitejs/plugin-vue-jsx'
import { resolve } from 'path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    vue(),
    vueJsx(),
    // Element Plus 自动导入
    AutoImport({
      resolvers: [ElementPlusResolver()],
      imports: [
        'vue',
        'vue-router',
        'pinia',
        {
          axios: [
            ['default', 'axios']
          ]
        }
      ],
      dts: true,
      eslintrc: {
        enabled: true
      }
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: true,
      // 只从指定的子目录扫描组件，避免重复
      dirs: [
        'src/components/common',
        'src/components/layout',
        'src/components/business'
      ],
      // 排除根目录下的重复组件
      include: [/\.vue$/],
      exclude: [/[/\\]node_modules[/\\]/, /[/\\]\.git[/\\]/, /src[/\\]components[/\\][^/\\]+\.vue$/]
    })
  ],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
      '@/components': resolve(__dirname, 'src/components'),
      '@/views': resolve(__dirname, 'src/views'),
      '@/utils': resolve(__dirname, 'src/utils'),
      '@/api': resolve(__dirname, 'src/api'),
      '@/stores': resolve(__dirname, 'src/stores'),
      '@/assets': resolve(__dirname, 'src/assets'),
      '@/types': resolve(__dirname, 'src/types')
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: `@use "@/styles/variables.scss" as *;`
      }
    }
  },
  server: {
    port: 5173,
    host: '0.0.0.0', // 明确绑定到所有接口
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // 开发环境使用本地后端
        changeOrigin: true,
        secure: false,
        // 配置代理请求大小限制
        timeout: 300000, // 5分钟超时
        // 配置请求头大小限制，避免431错误
        headers: {
          'Connection': 'keep-alive',
        },
        // 添加日志以便调试
        configure: (proxy, _options) => {
          proxy.on('error', (err, _req, _res) => {
            console.log('proxy error', err);
          });
          proxy.on('proxyReq', (proxyReq, req, _res) => {
            // 限制请求头大小，避免431错误
            const authHeader = proxyReq.getHeader('authorization')
            if (authHeader && typeof authHeader === 'string' && authHeader.length > 4096) {
              console.warn('Authorization header too large:', authHeader.length, 'characters')
              proxyReq.removeHeader('authorization')
            }
            
            console.log('Sending Request to the Target:', req.method, req.url);
            // 记录请求体大小
            if (req.headers['content-length']) {
              console.log('Request body size:', req.headers['content-length'], 'bytes');
            }
          });
          proxy.on('proxyRes', (proxyRes, req, _res) => {
            console.log('Received Response from the Target:', proxyRes.statusCode, req.url);
          });
        },
      }
    }
  },
  build: {
    outDir: 'dist',
    sourcemap: false,
    target: ['es2015', 'edge88', 'firefox78', 'chrome87', 'safari13.1'],
    rollupOptions: {
      output: {
        chunkFileNames: 'js/[name]-[hash].js',
        entryFileNames: 'js/[name]-[hash].js',
        assetFileNames: '[ext]/[name]-[hash].[ext]'
      }
    }
  },
  define: {
    // 定义PWA相关的环境变量
    __PWA_VERSION__: JSON.stringify(process.env.npm_package_version || '1.0.0'),
    __PWA_ENABLE__: JSON.stringify(true)
  },
  // optimizeDeps 配置已移除 element-plus/lib/locale/lang/zh-cn，避免 Vite 报错
})
