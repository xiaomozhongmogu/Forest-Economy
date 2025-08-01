<template>
  <el-card shadow="never" class="query-card">
    <el-form :inline="true">
      <slot></slot>

      <el-form-item>
        <el-button class="custom-green-button" @click="handleQuery">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
// 定义组件可以向外触发的事件
const emit = defineEmits(['query', 'reset']);

const handleQuery = () => {
  emit('query'); // 触发查询事件
};

const handleReset = () => {
  emit('reset'); // 触发重置事件
};
</script>

<style scoped>
/* 将原有的 query-card 相关样式完整地复制到这里 */
.query-card {
  margin-bottom: 24px;
  border-radius: 12px;
  border: 1px solid var(--border-color);
}
:deep(.query-card .el-form-item) {
  margin-bottom: 0;
}
.custom-green-button {
  background-color: var(--primary-green) !important;
  color: white !important;
  border-color: var(--primary-green) !important;
}
.custom-green-button:hover,
.custom-green-button:focus {
  background-color: var(--light-green) !important;
  border-color: var(--light-green) !important;
}
</style>
