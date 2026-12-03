// 通用前端缓存工具，支持 localStorage 和 sessionStorage

export const storage = {
  setLocal(key: string, value: any) {
    const data = typeof value === 'string' ? value : JSON.stringify(value)
    localStorage.setItem(key, data)
  },
  getLocal<T = any>(key: string): T | null {
    const raw = localStorage.getItem(key)
    if (!raw) return null
    try {
      return JSON.parse(raw)
    } catch {
      return raw as any
    }
  },
  removeLocal(key: string) {
    localStorage.removeItem(key)
  },
  clearLocal() {
    localStorage.clear()
  },
  setSession(key: string, value: any) {
    const data = typeof value === 'string' ? value : JSON.stringify(value)
    sessionStorage.setItem(key, data)
  },
  getSession<T = any>(key: string): T | null {
    const raw = sessionStorage.getItem(key)
    if (!raw) return null
    try {
      return JSON.parse(raw)
    } catch {
      return raw as any
    }
  },
  removeSession(key: string) {
    sessionStorage.removeItem(key)
  },
  clearSession() {
    sessionStorage.clear()
  }
}
