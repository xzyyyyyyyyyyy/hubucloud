<template>
  <div class="rich-text-editor">
    <div ref="editorRef" :placeholder="placeholder" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '请输入内容...'
  },
  height: {
    type: Number,
    default: 300
  }
})

const emit = defineEmits(['update:modelValue'])

const editorRef = ref()
let editor = null

// 简单的富文本编辑器实现（可以替换为更强大的编辑器如 TinyMCE 或 Quill）
onMounted(() => {
  // 创建一个简单的可编辑区域
  if (editorRef.value) {
    editorRef.value.contentEditable = true
    editorRef.value.style.minHeight = `${props.height}px`
    editorRef.value.style.border = '1px solid #dcdfe6'
    editorRef.value.style.borderRadius = '4px'
    editorRef.value.style.padding = '15px'
    editorRef.value.style.outline = 'none'
    editorRef.value.style.fontSize = '14px'
    editorRef.value.style.lineHeight = '1.6'
    
    // 设置初始内容
    if (props.modelValue) {
      editorRef.value.innerHTML = props.modelValue
    }
    
    // 监听输入变化
    editorRef.value.addEventListener('input', handleInput)
    editorRef.value.addEventListener('blur', handleBlur)
    
    // 添加工具栏
    addToolbar()
  }
})

const handleInput = () => {
  if (editorRef.value) {
    emit('update:modelValue', editorRef.value.innerHTML)
  }
}

const handleBlur = () => {
  if (editorRef.value) {
    emit('update:modelValue', editorRef.value.innerHTML)
  }
}

const addToolbar = () => {
  const toolbar = document.createElement('div')
  toolbar.className = 'editor-toolbar'
  toolbar.style.cssText = `
    border: 1px solid #dcdfe6;
    border-bottom: none;
    padding: 10px;
    background: #f8f9fa;
    border-radius: 4px 4px 0 0;
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
  `
  
  const buttons = [
    { command: 'bold', text: '粗体', title: '粗体 (Ctrl+B)' },
    { command: 'italic', text: '斜体', title: '斜体 (Ctrl+I)' },
    { command: 'underline', text: '下划线', title: '下划线 (Ctrl+U)' },
    { command: 'insertOrderedList', text: '有序列表', title: '有序列表' },
    { command: 'insertUnorderedList', text: '无序列表', title: '无序列表' },
    { command: 'justifyLeft', text: '左对齐', title: '左对齐' },
    { command: 'justifyCenter', text: '居中', title: '居中' },
    { command: 'justifyRight', text: '右对齐', title: '右对齐' },
    { command: 'removeFormat', text: '清除格式', title: '清除格式' }
  ]
  
  buttons.forEach(btn => {
    const button = document.createElement('button')
    button.type = 'button'
    button.textContent = btn.text
    button.title = btn.title
    button.style.cssText = `
      padding: 4px 8px;
      border: 1px solid #dcdfe6;
      background: #fff;
      border-radius: 4px;
      cursor: pointer;
      font-size: 12px;
      transition: all 0.2s;
    `
    
    button.addEventListener('click', (e) => {
      e.preventDefault()
      document.execCommand(btn.command, false, null)
      editorRef.value?.focus()
    })
    
    button.addEventListener('mouseenter', () => {
      button.style.background = '#f0f0f0'
    })
    
    button.addEventListener('mouseleave', () => {
      button.style.background = '#fff'
    })
    
    toolbar.appendChild(button)
  })
  
  editorRef.value.parentNode.insertBefore(toolbar, editorRef.value)
  editorRef.value.style.borderRadius = '0 0 4px 4px'
}

watch(() => props.modelValue, (newVal) => {
  if (editorRef.value && editorRef.value.innerHTML !== newVal) {
    editorRef.value.innerHTML = newVal || ''
  }
})

onUnmounted(() => {
  if (editorRef.value) {
    editorRef.value.removeEventListener('input', handleInput)
    editorRef.value.removeEventListener('blur', handleBlur)
  }
})
</script>

<style scoped>
.rich-text-editor {
  width: 100%;
}

:deep(.editor-toolbar button:hover) {
  background-color: #f0f0f0 !important;
}
</style>
