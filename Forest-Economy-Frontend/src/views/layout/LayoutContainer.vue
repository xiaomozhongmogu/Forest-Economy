<template>
  <el-container class="layout-container" :class="{ collapsed: isCollapse }">
    <el-aside width="auto" class="aside-container">
      <div class="logo-section">
        <span v-if="!isCollapse" class="logo-text">🌿 林下经济</span>
        <el-button text circle class="toggle-button" @click="toggleSidebar">
          <el-icon>
            <ArrowLeft v-if="!isCollapse" />
            <ArrowRight v-else />
          </el-icon>
        </el-button>
      </div>

      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#FFFFFF"
        text-color="#333333"
        active-text-color="#556B2F"
        router
        :default-openeds="['chat_history']"
      >
        <div class="new-project-wrapper">
          <el-button class="full-width-button" type="primary" plain @click="createNewProject">
            <el-icon><Plus /></el-icon>
            <span v-if="!isCollapse">新建项目</span>
          </el-button>
        </div>

        <el-menu-item index="/home">
          <el-icon><House /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        <el-menu-item index="/community">
          <el-icon><ChatDotRound /></el-icon>
          <template #title>社区</template>
        </el-menu-item>
        <el-menu-item index="/data_dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>数据看板</template>
        </el-menu-item>
        <el-sub-menu index="/resources">
          <template #title>
            <el-icon><Collection /></el-icon>
            <span v-if="!isCollapse">资源库</span>
          </template>
          <el-menu-item index="/resources/mushroom">林下食用菌培育技术</el-menu-item>
          <el-menu-item index="/resources/economy">中国各省林下经济产值</el-menu-item>
          <el-menu-item index="/resources/breeding">林下养殖最佳实践案例</el-menu-item>
          <el-menu-item index="/resources/medicine">林下药材种植指南</el-menu-item>
          <el-menu-item index="/resources/policy">林下经济政策扶持</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="data_management">
          <template #title>
            <el-icon><Search /></el-icon>
            <span v-if="!isCollapse">数据管理与分析</span>
          </template>
          <el-menu-item index="/farmerInfo">农户信息</el-menu-item>
          <el-menu-item index="/plotInfo">地块信息</el-menu-item>
          <el-menu-item index="/cropInfo">作物信息</el-menu-item>
          <el-menu-item index="/marketInfo">市场信息</el-menu-item>
        </el-sub-menu>
        <el-divider />
        <el-sub-menu index="chat_history">
          <template #title>
            <el-icon><Timer /></el-icon>
            <span v-if="!isCollapse">历史记录</span>
          </template>
          <el-menu-item
            v-for="conversation in chatStore.conversations"
            :key="conversation.id"
            :index="`/home/${conversation.id}`"
          >
            {{ conversation.title }}
          </el-menu-item>
          <!-- <el-menu-item index="/history" class="view-all-button">查看所有记录</el-menu-item> -->
        </el-sub-menu>
      </el-menu>

      <div class="bottom-section">
        <div class="action-button-wrapper">
          <el-button class="full-width-button" plain @click="$router.push('/user-manual')">
            <el-icon><Notebook /></el-icon>
            <span v-if="!isCollapse">用户手册</span>
          </el-button>
        </div>
        <el-divider />
        <div class="user-section">
          <el-button
            v-if="!isLoggedIn"
            type="success"
            class="login-button"
            @click="$router.push('/login')"
          >
            <span v-if="!isCollapse">登 录</span>
            <el-icon v-else><User /></el-icon>
          </el-button>
          <el-dropdown v-else @command="handleUserCommand" trigger="click" placement="top-end">
            <el-button class="user-info-button" :class="{ 'is-collapsed': isCollapse }">
              <el-icon><User /></el-icon>
              <span v-if="!isCollapse">{{ userStore.userInfo.username || '用户' }}</span>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-aside>

    <el-container class="main-container">
      <div class="content-wrapper">
        <router-view />
      </div>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  House,
  ChatDotRound,
  DataAnalysis,
  Collection,
  Search,
  ArrowLeft,
  ArrowRight,
  Plus,
  Notebook,
  User,
  Timer,
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/userStore'
// import { getUserConversationsApi } from '@/api/chat'
import { useChatStore } from '@/stores/chatStore'

const isCollapse = ref(false)
const userStore = useUserStore()
const chatStore = useChatStore()

// isLoggedIn 计算属性依然有用，可以用于控制UI显示，所以保留
const isLoggedIn = computed(() => userStore.isLoggedIn)
const route = useRoute()
const router = useRouter()
const activeMenu = computed(() => route.path)

// === 核心修改在这里 ===
// 监听 user ID 的变化，这是触发获取聊天记录最可靠的信号
watch(
  () => userStore.userInfo?.id,
  (newId) => {
    if (newId) {
      chatStore.fetchUserConversations()
    } else {
      chatStore.conversations = []
    }
  },
  { immediate: true },
)

const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

const createNewProject = () => {
  router.push('/home')
}

const handleUserCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
/* ===== 核心布局修改 ===== */
.aside-container {
  display: flex; /* 改为 flex 布局 */
  flex-direction: column; /* 垂直方向 */
  height: 100vh;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 1000;
  background-color: #ffffff;
  border-right: 1px solid #eaeaea;
  transition: width 0.3s ease;
}

/* ===== 1. 顶部Logo (固定) ===== */
.logo-section {
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0; /* 防止被压缩 */
}
.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #556b2f;
  white-space: nowrap;
}
.sidebar-menu.el-menu--collapse + .aside-container .logo-section {
  justify-content: center;
}

/* ===== 2. 菜单 (可滚动) ===== */
.sidebar-menu {
  flex-grow: 1; /* 占据所有剩余空间 */
  overflow-y: auto; /* 内容超出时，仅菜单区域滚动 */
  overflow-x: hidden;
  border-right: none;
}
.sidebar-menu:not(.el-menu--collapse) {
  width: 230px;
}
.sidebar-menu.el-menu--collapse {
  width: 64px;
}

/* -- 新建项目按钮样式 -- */
.new-project-wrapper {
  padding: 8px 12px 16px 12px;
}

/* -- 菜单项对齐修正 -- */
.el-menu-item,
:deep(.el-sub-menu__title) {
  /* 移除了所有 margin 和 width 计算，恢复默认对齐 */
  height: 44px;
}
.el-menu-item.is-active {
  background-color: #f0f5f0;
  font-weight: bold;
}
.el-menu-item:hover,
:deep(.el-sub-menu__title:hover) {
  background-color: #f5f7fa;
}

/* ===== 3. 底部区域 (固定) ===== */
.bottom-section {
  padding: 12px;
  flex-shrink: 0; /* 防止被压缩 */
}
.bottom-section .el-divider {
  margin: 12px 0;
}
.full-width-button,
.login-button,
.user-info-button {
  width: 100%;
  height: 40px;
  border-radius: 6px;
}
.login-button {
  letter-spacing: 2px;
}
.user-info-button {
  justify-content: flex-start;
  background-color: #f5f7fa;
  border-color: #eaeaea;
  color: #333333;
}
.user-info-button.is-collapsed {
  justify-content: center;
}
.user-info-button span {
  margin-left: 8px;
}

/* ===== 主内容区 (未做更改) ===== */
.main-container {
  flex-grow: 1;
  background-color: #f4f5f7;
  transition: margin-left 0.3s ease;
}
.layout-container:not(.collapsed) .main-container {
  margin-left: 230px;
}
.layout-container.collapsed .main-container {
  margin-left: 64px;
}
.content-wrapper {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}
.view-all-button {
  background-color: #f0f5f0;
  border: 1px solid #556b2f;
  border-radius: 4px;
  color: #556b2f;
  font-weight: bold;
  margin: 8px 12px;
  text-align: center;
}
.view-all-button:hover {
  background-color: #556b2f;
  color: #ffffff;
}
</style>
