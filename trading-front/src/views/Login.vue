<template>
  <div class="login-container">
    <div class="login-card">
      <h2>B2B交易平台</h2>
      <p class="subtitle">询报价管理模块</p>
      <el-form :model="form" :rules="rules" ref="formRef" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" show-password>
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleLogin" style="width:100%">
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="test-accounts">
        <p>测试账号:</p>
        <el-tag v-for="acc in accounts" :key="acc.label" style="margin:2px 4px;cursor:pointer"
                @click="fillAccount(acc)">
          {{ acc.label }}
        </el-tag>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import type { FormInstance } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({ username: 'buyer001', password: '123456' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const accounts = [
  { label: '需求方-张三', username: 'buyer001', password: '123456' },
  { label: '需求方-赵六', username: 'buyer002', password: '123456' },
  { label: '供应方-李四', username: 'seller001', password: '123456' },
  { label: '供应方-王五', username: 'seller002', password: '123456' },
  { label: '供应方-钱七', username: 'seller003', password: '123456' }
]

function fillAccount(acc: any) {
  form.username = acc.username
  form.password = acc.password
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const { data: res } = await login({ username: form.username, password: form.password })
    if (res.code === 200) {
      userStore.setToken(res.data.token)
      userStore.setUserInfo(res.data.userInfo)
      ElMessage.success('登录成功')
      router.push('/')
    }
  } catch (e) {
    // Error handled in interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
html.dark .login-container { background: linear-gradient(135deg, #1a1a3e 0%, #2d1b4e 100%); }

.login-card {
  width: 420px;
  padding: 40px;
  background: var(--el-bg-color);
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}
.login-card h2 { text-align: center; margin-bottom: 4px; color: var(--el-text-color-primary); }
.subtitle { text-align: center; color: var(--el-text-color-secondary); margin-bottom: 30px; }
.test-accounts { margin-top: 16px; font-size: 12px; color: var(--el-text-color-secondary); text-align: center; }
</style>
