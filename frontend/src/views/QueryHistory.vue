<template>
  <div class="history-container">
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
        <el-card class="history-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>📜 我的查询历史</span>
            </div>
          </template>
          <el-table :data="historyList" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="queryTime" label="查询时间" width="180" />
            <el-table-column prop="tableName" label="表名" width="150" />
            <el-table-column prop="queryParams" label="查询参数" show-overflow-tooltip>
              <template #default="{ row }">
                <span>{{ formatParams(row.queryParams) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="resultSize" label="返回行数" width="100" />
            <el-table-column prop="elapsedMs" label="耗时(ms)" width="100" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" link @click="reuseQuery(row)">复用</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchHistory"
            @current-change="fetchHistory"
            style="margin-top: 20px; justify-content: flex-end;"
          />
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
const historyList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const fetchHistory = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    const res = await axios.get('/api/history', {
      params: {
        page: currentPage.value - 1,
        size: pageSize.value
      },
      headers: { Authorization: `Bearer ${token}` }
    })
    historyList.value = res.data.content
    total.value = res.data.totalElements
  } catch (error) {

  } finally {
    loading.value = false
  }
}

const formatParams = (paramsJson) => {
  try {
    const params = JSON.parse(paramsJson)
    return `startRow: ${params.startRow || '-'}, endRow: ${params.endRow || '-'}, limit: ${params.limit}`
  } catch {
    return paramsJson
  }
}

const reuseQuery = (row) => {
  try {
    const params = JSON.parse(row.queryParams)
    sessionStorage.setItem('reuseQuery', JSON.stringify({
      tableName: row.tableName,
      ...params
    }))
    router.push('/tables')
  } catch {
    ElMessage.warning('无法复用该查询')
  }
}

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    router.push('/login')
  }
}

onMounted(() => {
  fetchHistory()
})
</script>

<style scoped>
.history-container {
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
.history-card {
  border-radius: 8px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
