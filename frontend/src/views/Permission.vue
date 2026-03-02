<template>
  <div class="permission-container">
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
        <el-card class="permission-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>🔑 表权限管理</span>
            </div>
          </template>
          <el-form :inline="true" class="select-form">
            <el-form-item label="选择表">
              <el-select 
                v-model="selectedTableId" 
                placeholder="请选择表" 
                @change="fetchPermissions" 
                style="width: 300px;"
                filterable
              >
                <el-option
                  v-for="table in tables"
                  :key="table.id"
                  :label="`${table.tableName} (${table.description || '无描述'})`"
                  :value="table.id"
                />
              </el-select>
            </el-form-item>
          </el-form>

          <div v-if="selectedTableId">
            <el-table :data="rolePermissions" border style="width: 100%">
              <el-table-column prop="roleName" label="角色" width="180">
                <template #default="{ row }">
                  <el-tag>{{ row.roleName }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="权限">
                <template #default="{ row }">
                  <el-checkbox-group v-model="row.permissions">
                    <el-checkbox label="READ">读</el-checkbox>
                    <el-checkbox label="WRITE">写</el-checkbox>
                    <el-checkbox label="ADMIN">管理</el-checkbox>
                  </el-checkbox-group>
                </template>
              </el-table-column>
            </el-table>
            <div style="margin-top: 20px; text-align: right;">
              <el-button type="primary" @click="savePermissions">保存权限</el-button>
              <el-button @click="resetPermissions">重置</el-button>
            </div>
          </div>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import axios from 'axios'
import { permissionsStore } from '../store/permissions'

const router = useRouter()
const route = useRoute()
const activeMenu = computed(() => route.path)

const isAdmin = computed(() => {
  return localStorage.getItem('role') === 'ROLE_ADMIN'
})

const username = ref(localStorage.getItem('username') || 'admin')
const tables = ref([])
const roles = ref([])
const selectedTableId = ref('')
const rolePermissions = ref([])

// 获取表列表
const fetchTables = async () => {
  try {
    const token = localStorage.getItem('token')
    const res = await axios.get('/api/tables', {
      headers: { Authorization: `Bearer ${token}` }
    })
    tables.value = res.data
  } catch (error) {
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

// 获取指定表的权限
const fetchPermissions = async () => {
  if (!selectedTableId.value) return
  try {
    const token = localStorage.getItem('token')
    const res = await axios.get(`/api/permissions/table/${selectedTableId.value}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    const permissionsData = res.data
    // 构建 rolePermissions 数组，与所有角色对齐
    rolePermissions.value = roles.value.map(role => {
      const perms = permissionsData
        .filter(p => p.id.roleId === role.id)
        .map(p => p.id.permission)
      return {
        roleId: role.id,
        roleName: role.name,
        permissions: perms
      }
    })
  } catch (error) {

  }
}

// 保存权限
const savePermissions = async () => {
  if (!selectedTableId.value) return
  const payload = {
    tableId: selectedTableId.value,
    rolePermissions: rolePermissions.value.map(rp => ({
      roleId: rp.roleId,
      permissions: rp.permissions
    }))
  }
  try {
    const token = localStorage.getItem('token')
    await axios.post(`/api/permissions/table/${selectedTableId.value}`, payload, {
      headers: { Authorization: `Bearer ${token}` }
    })
    ElMessage.success('权限保存成功')
  } catch (error) {
    ElMessage.error('保存失败：' + (error.response?.data?.message || error.message))
  }
}

// 重置当前表的权限（重新获取）
const resetPermissions = () => {
  fetchPermissions()
}

// 退出登录
const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    router.push('/login')
  }
}

// 从 URL 参数中获取 tableId
const initFromQuery = () => {
  const tableId = route.query.tableId
  if (tableId) {
    selectedTableId.value = tableId
    fetchPermissions()
  }
}

onMounted(() => {
  fetchTables()
  fetchRoles()
  initFromQuery()
})
</script>

<style scoped>
.permission-container {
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
.permission-card {
  border-radius: 8px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.select-form {
  display: flex;
  align-items: center;
}
</style>
