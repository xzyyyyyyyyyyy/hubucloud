// 通用 WebSocket 客户端封装，支持自动重连、消息推送、事件订阅

export type WebSocketMessageHandler = (data: any) => void

export class WebSocketClient {
  private ws: WebSocket | null = null
  private readonly url: string
  private readonly reconnectInterval = 3000
  private readonly handlers: WebSocketMessageHandler[] = []
  private reconnectTimer: any = null

  constructor(url: string) {
    this.url = url
    this.connect()
  }

  private connect() {
    this.ws = new WebSocket(this.url)
    this.ws.onopen = () => {
      // 连接成功
      this.clearReconnect()
    }
    this.ws.onmessage = (event) => {
      let data = event.data
      try { data = JSON.parse(event.data) } catch {}
      this.handlers.forEach(h => h(data))
    }
    this.ws.onclose = () => {
      this.reconnect()
    }
    this.ws.onerror = () => {
      this.reconnect()
    }
  }

  private reconnect() {
    this.clearReconnect()
    this.reconnectTimer = setTimeout(() => this.connect(), this.reconnectInterval)
  }

  private clearReconnect() {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
  }

  send(data: any) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(typeof data === 'string' ? data : JSON.stringify(data))
    }
  }

  onMessage(handler: WebSocketMessageHandler) {
    this.handlers.push(handler)
  }

  close() {
    this.clearReconnect()
    this.ws?.close()
  }
}

// 单例用法示例：
// const ws = new WebSocketClient('ws://localhost:8080/ws/simple')
// ws.onMessage(data => { ... })
// ws.send({ type: 'ping' })
