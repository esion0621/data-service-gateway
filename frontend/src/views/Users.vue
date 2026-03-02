<template>
  <div class="users-container">
    <el-container>
      <el-header style="background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.1);">
        <div class="header-content">
          <div class="logo">📊 数据服务平台</div>
          <div class="nav-menu">
            <el-menu mode="horizontal" :ellipsis="false" :default-active="activeMenu" router>
              <el-menu-item index="/tables">表管理</el-menu-item>
              <el-menu-item index="/history">查询历史</el-menu-item>
              <el-menu-item index="/users" v-if="permissionsStore.isAdmin">用户管理</el-menu-item>
              <el-menu-item index="/permission" v-if="permissionsStore.isAdmin">权限管理</el-menu-item>
            </el-menu>
          </div>
          <div class="user-info">
            <el-dropdown @command="handleCommand">
              <span class="el-dropdown-link">
                {{ username }} <el-icon><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>
      <el-main style="background: #f5f7fa; padding: 20px;">
        <el-card class="user-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>👥 用户管理</span>
              <el-button type="primary" :icon="Plus" @click="handleAdd">新增用户</el-button>
            </div>
          </template>
          <el-table :data="users" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="enabled" label="状态">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'danger'">
                  {{ row.enabled ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="180" />
            <el-table-column label="角色">
              <template #default="{ row }">
                <el-tag v-for="role in row.roles" :key="role.id" size="small" style="margin-right: 5px;">
                  {{ role.name }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <el-button size="small" :icon="Edit" @click="handleEdit(row)">编辑</el-button>
                <el-button size="small" :icon="Key" @click="handleResetPassword(row)">重置密码</el-button>
                <el-button size="small" type="danger" :icon="Delete" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-main>
    </el-container>

    <!-- 新增/编辑用户对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="currentUser" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="currentUser.username" />
        </el-form-item>
        <el-form-item label="密码" v-if="!currentUser.id">
          <el-input v-model="currentUser.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="currentUser.enabled" active-text="启用" inactive-text="禁用" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="currentUser.roleIds" multiple placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="role in roles"
              :key="role.id"
              :label="role.name"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveUser">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 重置密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="重置密码" width="400px">
      <el-form :model="passwordForm" label-width="80px">
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmResetPassword">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Key, ArrowDown } from '@element-plus/icons-vue'
import axios from 'axios'
import { permissionsStore } from '../store/permissions'

const router = useRouter()
const route = useRoute()
const activeMenu = computed(() => route.path)

const isAdmin = computed(() => {
  return localStorage.getItem('role') === 'ROLE_ADMIN'
})

const username = ref(localStorage.getItem('username') || 'admin')
const users = ref([])
const roles = ref([])
const loading = ref(false)

// 用户表单
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const currentUser = ref({
  id: null,
  username: '',
  password: '',
  enabled: true,
  roleIds: []
})

// 重置密码
const passwordDialogVisible = ref(false)
const passwordForm = ref({
  userId: null,
  newPassword: ''
})

// 获取用户列表
const fetchUsers = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    const res = await axios.get('/api/users', {
      headers: { Authorization: `Bearer ${token}` }
    })
    users.value = res.data
  } catch (error) {

  } finally {
    loading.value = false
  }
}

// 获取角色列表
const fetchRoles = async () => {
  try {
    const token = localStorage.getItem('token')
    const res = await axios.get('/api/roles', {
      headers: { Authorization: `Bearer ${token}` }
    })
    roles.value = res.data
  } catch (error) {

  }
}

// 新增用户
const handleAdd = () => {
  dialogTitle.value = '新增用户'
  currentUser.value = {
    id: null,
    username: '',
    password: '',
    enabled: true,
    roleIds: []
  }
  dialogVisible.value = true
}

// 编辑用户
const handleEdit = (row) => {
  dialogTitle.value = '编辑用户'
  currentUser.value = {
    id: row.id,
    username: row.username,
    enabled: row.enabled,
    roleIds: row.roles.map(r => r.id)
  }
  dialogVisible.value = true
}

// 保存用户
const saveUser = async () => {
  if (!currentUser.value.username) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (!currentUser.value.id && !currentUser.value.password) {
    ElMessage.warning('请输入密码')
    return
  }
  const token = localStorage.getItem('token')
  try {
    if (currentUser.value.id) {
      await axios.put(`/api/users/${currentUser.value.id}`, currentUser.value, {
        headers: { Authorization: `Bearer ${token}` }
      })
      ElMessage.success('更新成功')
    } else {
      await axios.post('/api/users', currentUser.value, {
        headers: { Authorization: `Bearer ${token}` }
      })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchUsers()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 删除用户
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除用户 ${row.username} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const token = localStorage.getItem('token')
    await axios.delete(`/api/users/${row.id}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    ElMessage.success('删除成功')
    fetchUsers()
  }).catch(() => {})
}

// 重置密码弹窗
const handleResetPassword = (row) => {
  passwordForm.value.userId = row.id
  passwordForm.value.newPassword = ''
  passwordDialogVisible.value = true
}

// 确认重置密码
const confirmResetPassword = async () => {
  if (!passwordForm.value.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  const token = localStorage.getItem('token')
  try {
    await axios.put(`/api/users/${passwordForm.value.userId}/password`, {
      newPassword: passwordForm.value.newPassword
    }, {
      headers: { Authorization: `Bearer ${token}` }
    })
    ElMessage.success('密码重置成功')
    passwordDialogVisible.value = false
  } catch (error) {
    ElMessage.error('重置失败')
  }
}

// 退出登录
const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    router.push('/login')
  }
}

onMounted(() => {
  fetchUsers()
  fetchRoles()
})
</script>

<style scoped>
.users-container {
  min-height: 100vh;
  background: #f5f7fa;
}
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}
.logo {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  flex-shrink: 0;
  margin-right: 40px;
}
.nav-menu {
  flex: 1;
}
.nav-menu .el-menu {
  border-bottom: none;
}
.user-info {
  cursor: pointer;
  flex-shrink: 0;
}
.el-dropdown-link {
  display: flex;
  align-items: center;
  color: #333;
}
.user-card {
  border-radius: 8px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
