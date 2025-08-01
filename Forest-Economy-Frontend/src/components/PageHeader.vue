<template>
  <el-card shadow="never" class="page-header-card">
    <div class="header-content">
      <h1 class="page-title">{{ title }}</h1>
      <el-button
        v-if="buttonText"
        class="custom-green-button"
        :icon="EditPen"
        @click="onButtonClick"
      >
        {{ buttonText }}
      </el-button>
    </div>
    <p class="page-description">{{ description }}</p>
  </el-card>
</template>

<script setup>
import { EditPen } from '@element-plus/icons-vue';

// 1. 定义组件可以接收的外部属性 (props)
defineProps({
  title: {
    type: String,
    required: true, // 标题是必需的
    default: '页面标题'
  },
  description: {
    type: String,
    required: true,
    default: '页面描述信息'
  },
  buttonText: {
    type: String, // 按钮文字不是必需的，如果没有传，则不显示按钮
    default: ''
  }
});

// 2. 定义组件可以向外触发的事件 (emits)
const emit = defineEmits(['button-click']);

// 3. 内部方法，当按钮被点击时，触发向外的 'button-click' 事件
const onButtonClick = () => {
  emit('button-click');
};
</script>

<style scoped>
/* 将原有的 page-header-card 相关样式完整地复制到这里 */
.page-header-card {
  margin-bottom: 24px;
  border: none;
  background-color: #ffffff;
  border-radius: 12px;
}
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--primary-green); /* 确保你的全局 CSS 或根组件定义了这些变量 */
}
.page-description {
  margin: 8px 0 0 0;
  color: var(--text-color-secondary);
  font-size: 14px;
}
.custom-green-button {
  background-color: var(--primary-green) !important;
  color: white !important;
  border-color: var(--primary-green) !important;
  transition: all 0.3s;
}
.custom-green-button:hover,
.custom-green-button:focus {
  background-color: var(--light-green) !important;
  border-color: var(--light-green) !important;
  color: white !important;
}
</style>
