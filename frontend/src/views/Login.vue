<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>数据服务平台</h2>
          <p>Data Service Gateway</p>
        </div>
      </template>
      <el-form :model="form" @submit.prevent="handleLogin">
        <el-form-item>
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            size="large"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            @click="handleLogin"
            size="large"
            style="width: 100%"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import axios from 'axios'
import { permissionsStore } from '../store/permissions'

const router = useRouter()
const loading = ref(false)
const form = ref({
  username: '',
  password: ''
})

const fetchPermissions = async () => {
  const token = localStorage.getItem('token')
  try {
    const res = await axios.get('/api/users/permissions', {
      headers: { Authorization: `Bearer ${token}` }
    })
    permissionsStore.setPermissions(res.data)
  } catch (error) {
    console.error('获取权限失败', error)
    ElMessage.warning('获取权限失败，部分功能可能受限')
  }
}

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await axios.post('/api/auth/login', form.value)
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('username', res.data.username)
    localStorage.setItem('role', res.data.role)
    await fetchPermissions()
    ElMessage.success('登录成功')
    router.push('/tables')
  } catch (error) {
    ElMessage.error('登录失败：' + (error.response?.data?.message || '用户名或密码错误'))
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
.login-card {
  width: 400px;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.9);
}
.card-header {
  text-align: center;
}
.card-header h2 {
  margin: 0;
  color: #333;
  font-weight: 500;
}
.card-header p {
  margin: 5px 0 0;
  color: #666;
  font-size: 14px;
}
</style>
