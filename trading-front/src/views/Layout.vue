<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="header-left">
        <h3>B2B交易平台 - 询报价模块</h3>
      </div>
      <div class="header-right">
        <el-tag :type="userStore.isBuyer() ? 'primary' : 'success'">
          {{ userStore.isBuyer() ? '需求方' : '供应方' }}
        </el-tag>
        <span style="margin: 0 12px">{{ userStore.userInfo?.realName }}</span>
        <span style="color:#909399;font-size:12px">{{ userStore.userInfo?.companyName }}</span>
        <el-dropdown trigger="click" @command="theme.setTheme" style="margin-left:8px">
          <el-button text style="font-size:18px;color:#fff">
            <el-icon><component :is="theme.currentIcon()" /></el-icon>
            <span style="font-size:13px;margin-left:4px">{{ theme.currentLabel() }}</span>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="auto">
                <el-icon><Monitor /></el-icon> 跟随系统
                <el-icon v-if="theme.themeMode === 'auto'" style="margin-left:8px" color="var(--el-color-primary)"><Check /></el-icon>
              </el-dropdown-item>
              <el-dropdown-item command="light">
                <el-icon><Sunny /></el-icon> 亮色模式
                <el-icon v-if="theme.themeMode === 'light'" style="margin-left:8px" color="var(--el-color-primary)"><Check /></el-icon>
              </el-dropdown-item>
              <el-dropdown-item command="dark">
                <el-icon><Moon /></el-icon> 暗色模式
                <el-icon v-if="theme.themeMode === 'dark'" style="margin-left:8px" color="var(--el-color-primary)"><Check /></el-icon>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button text @click="handleLogout" style="margin-left:8px">退出</el-button>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px" class="sidebar">
        <el-menu :default-active="route.path" router :ellipsis="false">
          <template v-if="userStore.isBuyer()">
            <el-menu-item index="/rfq/my">
              <el-icon><Document /></el-icon>
              <span>我的询价</span>
            </el-menu-item>
            <el-menu-item index="/rfq/create">
              <el-icon><Plus /></el-icon>
              <span>创建询价</span>
            </el-menu-item>
          </template>
          <template v-if="userStore.isSeller()">
            <el-menu-item index="/rfq/received">
              <el-icon><Message /></el-icon>
              <span>收到的询价</span>
            </el-menu-item>
            <el-menu-item index="/quote/my">
              <el-icon><Document /></el-icon>
              <span>我的报价</span>
            </el-menu-item>
            <el-menu-item index="/quote/proactive/create">
              <el-icon><Plus /></el-icon>
              <span>主动报价</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useTheme } from '@/stores/theme'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const theme = useTheme()

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style>
.layout { height: 100vh; }
.header {
  display: flex; justify-content: space-between; align-items: center;
  background: #304156; color: #fff; padding: 0 24px;
  position: sticky; top: 0; z-index: 100;
  transition: background 0.3s;
}
html.dark .header { background: #1a1a2e; }

.sidebar {
  background: var(--el-bg-color-page);
  border-right: 1px solid var(--el-border-color-light);
  padding-top: 8px; transition: background 0.3s, border-color 0.3s;
}
.main-content {
  background: var(--el-bg-color);
  padding: 20px; overflow-y: auto;
  height: calc(100vh - 60px); transition: background 0.3s;
}
.header h3 { color: #fff; margin: 0; }
.header-right { display: flex; align-items: center; color: #fff; }
</style>
