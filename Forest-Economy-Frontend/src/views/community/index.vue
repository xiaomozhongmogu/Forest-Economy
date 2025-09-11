<template>
  <div class="community-page-container">
    <PageHeader
      title="社区动态"
      description="在这里查询、添加、编辑和管理社区动态。"
      button-text="发布新帖"
      @button-click="openDialog('add')"
    />

    <el-scrollbar height="calc(100vh - 200px)" @scroll="handleScroll" ref="scrollbarRef">
      <el-space direction="vertical" alignment="stretch" fill class="post-list-space">
        <el-card v-for="post in posts" :key="post.id" class="post-card" shadow="hover">
          <template #header>
            <div class="post-header">
              <span class="post-title">{{ post.title }}</span>
            </div>
          </template>

          <p class="post-content">{{ post.content }}</p>

          <el-divider class="post-divider" />

          <div class="post-meta">
            <el-tag type="info" size="small" effect="plain" round>
              <el-icon :size="14" style="margin-right: 4px"><User /></el-icon>
              {{ post.author }}
            </el-tag>
            <span class="post-time">
              <el-icon :size="14" style="margin-right: 4px"><Clock /></el-icon>
              发布于 {{ formatDateTime(post.postDate) }}
            </span>
          </div>
        </el-card>

        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
          <el-icon class="is-loading" size="24"><Loading /></el-icon>
          <span style="margin-left: 8px">加载中...</span>
        </div>

        <!-- 没有更多数据提示 -->
        <div v-if="!hasMore && posts.length > 0" class="no-more-container">
          <el-divider>
            <span class="no-more-text">没有更多内容了</span>
          </el-divider>
        </div>

        <!-- 空状态 -->
        <el-empty v-if="!loading && posts.length === 0" description="暂无社区动态" />
      </el-space>
    </el-scrollbar>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" center>
      <template #header>
        <div class="custom-dialog-header">
          <h2 class="custom-dialog-title">{{ dialogTitle }}</h2>
        </div>
      </template>
      <el-form :model="postForm" :rules="formRules" ref="postFormRef" label-width="80px">
        <el-form-item label="帖子标题" prop="title">
          <el-input v-model="postForm.title" placeholder="请输入帖子标题"></el-input>
        </el-form-item>
        <el-form-item label="帖子内容" prop="content">
          <el-input
            v-model="postForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入帖子内容"
          ></el-input>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button class="custom-green-button" @click="handleSubmit">确定发布</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, nextTick } from 'vue'
import { User, Clock, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import { getCommunityPostsApi, createCommunityPostApi } from '@/api/community.js'
import { formatDateTime } from '@/utils/date.js'
import { useUserStore } from '@/stores/userStore.js'

// 响应式数据
const posts = ref([])
const page = ref(1)
const pageSize = 10
const loading = ref(false)
const hasMore = ref(true)
const scrollbarRef = ref()

// --- 新增：对话框和表单相关状态 ---
const dialogVisible = ref(false)
const dialogTitle = ref('发布新帖')
const postFormRef = ref(null)
const postForm = ref({
  title: '',
  content: '',
})
const formRules = reactive({
  title: [{ required: true, message: '请输入帖子标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入帖子内容', trigger: 'blur' }],
})

const userStore = useUserStore()

// 获取社区帖子数据
const fetchPosts = async (isRefresh = false) => {
  if (loading.value || (!hasMore.value && !isRefresh)) return

  loading.value = true

  // 如果是刷新操作，重置状态
  if (isRefresh) {
    page.value = 1
    posts.value = []
    hasMore.value = true
  }

  try {
    const res = await getCommunityPostsApi(page.value, pageSize)

    const newPosts = res.data.rows || []

    if (newPosts.length < pageSize) {
      hasMore.value = false
    }

    posts.value.push(...newPosts)
    page.value += 1
  } catch (error) {
    console.error('获取社区帖子失败:', error)
    ElMessage.error('获取社区帖子失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 处理滚动事件
const handleScroll = ({ scrollTop }) => {
  const scrollbar = scrollbarRef.value
  if (!scrollbar) return

  const { clientHeight, scrollHeight } = scrollbar.wrapRef

  // 当滚动到底部附近时加载更多数据
  if (scrollHeight - scrollTop - clientHeight < 100) {
    fetchPosts()
  }
}

// --- 修改：打开对话框逻辑 ---
const openDialog = (type) => {
  if (type === 'add') {
    dialogVisible.value = true
    dialogTitle.value = '发布新帖'
    nextTick(() => {
      postFormRef.value?.resetFields()
      postForm.value = { title: '', content: '' }
    })
  } else {
    ElMessage.info('该功能开发中...')
  }
}

// --- 新增：提交表单逻辑 ---
const handleSubmit = () => {
  postFormRef.value.validate(async (valid) => {
    if (valid) {
      const payload = {
        ...postForm.value,
        authorId: userStore.userInfo.id, // 从 userStore 获取用户ID
      }

      try {
        const res = await createCommunityPostApi(payload)
        if (res && res.code) {
          ElMessage.success('帖子发布成功！')
          dialogVisible.value = false
          fetchPosts(true) // 刷新列表
        } else {
          ElMessage.error(res.message || '发布失败！')
        }
      } catch (error) {
        console.error('发布帖子失败:', error)
        ElMessage.error('操作失败，请重试！')
      }
    } else {
      ElMessage.warning('请检查表单填写是否正确！')
    }
  })
}

// 组件挂载时获取初始数据
onMounted(() => {
  fetchPosts()
})
</script>

<style scoped>
:root {
  --primary-green: #556b2f;
  --light-green: #6c8145;
  --border-color: #e8e0d0;
  --background-color-page: #fdfbf7;
  --background-color-card: #ffffff;
  --text-color-primary: #3c2a1a;
  --text-color-secondary: #7d7060;
}

.community-page-container {
  padding: 24px;
  background-color: var(--background-color-page);
  min-height: 100vh;
}

/* 自定义绿色按钮样式 */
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

/* 新增：对话框样式 */
.dialog-footer {
  text-align: right;
}

:deep(.el-dialog__header) {
  border-bottom: 1px solid var(--border-color);
  padding-bottom: 15px;
  text-align: left;
}

.custom-dialog-header {
  text-align: left;
  padding-bottom: 0;
}

.custom-dialog-title {
  font-weight: 600;
  font-size: large;
  color: var(--primary-green);
  margin: 0;
  display: block;
}

/* 帖子列表 */
.post-list-space {
  width: 100%;
  padding: 0 8px;
}

.post-card {
  border-radius: 12px;
  border: 1px solid var(--border-color);
  transition: box-shadow 0.3s ease-in-out;
}

.post-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.post-header {
  font-size: 18px;
  font-weight: 600;
  color: var(--primary-green);
}

.post-content {
  font-size: 15px;
  color: var(--text-color-primary);
  line-height: 1.7;
  white-space: pre-wrap;
  margin: 0;
  padding: 0 4px;
}

.post-divider {
  margin: 20px 0;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: var(--text-color-secondary);
}

.post-time {
  display: flex;
  align-items: center;
}

/* 加载状态样式 */
.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  color: var(--text-color-secondary);
}

.no-more-container {
  padding: 20px 0;
}

.no-more-text {
  color: var(--text-color-secondary);
  font-size: 14px;
}

/* 深度选择器，微调 Element Plus 组件内部样式 */
:deep(.el-card__header) {
  border-bottom: 1px solid #f0ebe5;
}

:deep(.el-tag) {
  background-color: transparent !important;
  border-style: dashed;
}

:deep(.el-scrollbar__view) {
  padding-bottom: 20px;
}
</style>
