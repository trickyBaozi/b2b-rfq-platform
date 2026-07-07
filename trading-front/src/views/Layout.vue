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
        <el-button text @click="handleLogout" style="margin-left:16px">退出</el-button>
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

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #304156;
  color: #fff;
  padding: 0 24px;
}
.header h3 { color: #fff; margin: 0; }
.header-right { display: flex; align-items: center; color: #fff; }
.sidebar { background: #f5f7fa; border-right: 1px solid #e4e7ed; padding-top: 8px; }
.main-content { background: #f0f2f5; padding: 20px; overflow-y: auto; }
</style>
