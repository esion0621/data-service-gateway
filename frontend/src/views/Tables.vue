<template>
  <div class="tables-container">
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
        <!-- 表元数据卡片 -->
        <el-card class="table-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>HBase 表元数据</span>
              <el-button type="primary" :icon="Plus" @click="handleAdd" v-if="permissionsStore.isAdmin">新增表</el-button>
            </div>
          </template>
          <el-table :data="tables" stripe style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="tableName" label="表名" />
            <el-table-column prop="columnFamilies" label="列族" />
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
            <el-table-column prop="dataSource" label="数据来源" />
            <el-table-column prop="enabled" label="状态">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'danger'">
                  {{ row.enabled ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="250">
              <template #default="{ row }">
                <el-button size="small" :icon="Edit" @click="handleEdit(row)" v-if="canEditTable(row)">编辑</el-button>
                <el-button size="small" :icon="Lock" @click="managePermission(row)" v-if="permissionsStore.isAdmin">权限</el-button>
                <el-button size="small" type="danger" :icon="Delete" @click="handleDelete(row)" v-if="canDeleteTable(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <!-- 高级查询卡片 -->
        <el-card class="query-card" shadow="hover" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>🔍 多表数据查询</span>
              <el-tag type="info" size="small">支持选择表、指定列族、RowKey范围</el-tag>
            </div>
          </template>
          <el-form :model="queryForm" label-width="100px">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="选择表">
                  <el-select 
                    v-model="queryForm.tableName" 
                    placeholder="请选择表"
                    filterable
                    @change="handleTableChange"
                  >
                    <el-option 
                      v-for="t in tables" 
                      :key="t.id" 
                      :label="`${t.tableName} (${t.description || '无描述'})`" 
                      :value="t.tableName" 
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="起始RowKey">
                  <el-input v-model="queryForm.startRow" placeholder="可选" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="结束RowKey">
                  <el-input v-model="queryForm.endRow" placeholder="可选" />
                </el-form-item>
              </el-col>
            </el-row>

            <!-- 列族选择区域 -->
            <el-form-item label="选择列族" v-if="columnFamiliesList.length > 0">
              <el-checkbox-group v-model="selectedFamilies">
                <el-checkbox 
                  v-for="family in columnFamiliesList" 
                  :key="family" 
                  :label="family"
                >
                  {{ family }}
                </el-checkbox>
              </el-checkbox-group>
              <div style="margin-top: 8px;">
                <el-button type="primary" link @click="selectAllFamilies">全选</el-button>
                <el-button type="primary" link @click="clearAllFamilies">清空</el-button>
                <span style="color: #909399; margin-left: 12px;">
                  不选则返回所有列
                </span>
              </div>
            </el-form-item>

            <el-form-item>
              <el-button 
                type="primary" 
                @click="executeQuery" 
                :loading="queryLoading"
                size="large"
                :disabled="!canQuerySelectedTable"
              >
                执行查询
              </el-button>
              <el-button @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-form>

          <!-- 查询结果 -->
          <div v-if="queryResult.rows" style="margin-top: 20px;">
            <el-divider />
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <h3>查询结果 ({{ queryResult.totalRows }} 行)</h3>
              <el-button type="success" plain size="small" @click="exportResult">导出JSON</el-button>
            </div>
            <el-table :data="queryResult.rows" stripe style="width: 100%" border>
              <el-table-column prop="rowKey" label="RowKey" fixed="left" width="200" />
              <template v-for="col in dynamicColumns" :key="col">
                <el-table-column :prop="col" :label="col" min-width="150" />
              </template>
            </el-table>
            <div style="margin-top: 10px; color: #909399; font-size: 12px; display: flex; gap: 20px;">
              <span>📦 数据来源: {{ queryResult.dataSource || '未知' }}</span>
              <span>⚡ 耗时: {{ queryResult.elapsedMs }} ms</span>
            </div>
          </div>
        </el-card>
      </el-main>
    </el-container>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="currentTable" label-width="100px">
        <el-form-item label="表名">
          <el-input v-model="currentTable.tableName" />
        </el-form-item>
        <el-form-item label="列族">
          <el-input v-model="currentTable.columnFamilies" placeholder="逗号分隔,如 info,event" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="currentTable.description" type="textarea" />
        </el-form-item>
        <el-form-item label="数据来源">
          <el-input v-model="currentTable.dataSource" placeholder="例如 kafka:user_behavior" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="currentTable.enabled" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveTable">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, ArrowDown, Lock } from '@element-plus/icons-vue'
import axios from 'axios'
import { permissionsStore } from '../store/permissions'

const router = useRouter()
const route = useRoute()
const activeMenu = computed(() => route.path)

const username = ref(localStorage.getItem('username') || 'admin')
const tables = ref([])
const loading = ref(false)

// 判断当前用户对某个表是否有指定权限
const canEditTable = (table) => permissionsStore.hasTablePermission(table.tableName, 'WRITE') || permissionsStore.hasTablePermission(table.tableName, 'ADMIN')
const canDeleteTable = (table) => permissionsStore.hasTablePermission(table.tableName, 'ADMIN')
const canQueryTable = (table) => permissionsStore.hasTablePermission(table.tableName, 'READ') || permissionsStore.isAdmin

const canAddTable = computed(() => permissionsStore.isAdmin)
const canQuerySelectedTable = computed(() => {
  if (!queryForm.value.tableName) return false
  return permissionsStore.hasTablePermission(queryForm.value.tableName, 'READ') || permissionsStore.isAdmin
})

// 查询表单
const queryForm = ref({
  tableName: '',
  startRow: '',
  endRow: '',
  limit: 100,
  columns: []
})
const selectedFamilies = ref([])
const queryLoading = ref(false)
const queryResult = ref({})

const columnFamiliesList = computed(() => {
  if (!queryForm.value.tableName) return []
  const table = tables.value.find(t => t.tableName === queryForm.value.tableName)
  if (!table || !table.columnFamilies) return []
  return table.columnFamilies.split(',').map(f => f.trim()).filter(f => f)
})

const dynamicColumns = computed(() => {
  if (queryResult.value.rows && queryResult.value.rows.length > 0) {
    const firstRow = queryResult.value.rows[0]
    return Object.keys(firstRow).filter(key => key !== 'rowKey')
  }
  return []
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增表')
const currentTable = ref({
  tableName: '',
  columnFamilies: '',
  description: '',
  dataSource: '',
  enabled: true
})

const fetchTables = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    const res = await axios.get('/api/tables', {
      headers: { Authorization: `Bearer ${token}` }
    })
    tables.value = res.data
  } catch (error) {
    ElMessage.error('获取表列表失败')
  } finally {
    loading.value = false
  }
}

const handleTableChange = () => {
  selectedFamilies.value = []
  queryResult.value = {}
}

const selectAllFamilies = () => {
  selectedFamilies.value = [...columnFamiliesList.value]
}

const clearAllFamilies = () => {
  selectedFamilies.value = []
}

const executeQuery = async () => {
  if (!queryForm.value.tableName) {
    ElMessage.warning('请先选择表')
    return
  }
  const params = {
    tableName: queryForm.value.tableName,
    limit: queryForm.value.limit
  }
  if (queryForm.value.startRow) params.startRow = queryForm.value.startRow
  if (queryForm.value.endRow) params.endRow = queryForm.value.endRow
  if (selectedFamilies.value.length > 0) {
    params.columns = selectedFamilies.value.map(f => `${f}:`)
  }

  queryLoading.value = true
  try {
    const token = localStorage.getItem('token')
    const res = await axios.post('/api/query', params, {
      headers: { Authorization: `Bearer ${token}` }
    })
    queryResult.value = res.data
    ElMessage.success(`查询成功，返回 ${res.data.totalRows} 行`)
  } catch (error) {
    ElMessage.error('查询失败：' + (error.response?.data?.message || error.message))
  } finally {
    queryLoading.value = false
  }
}

const resetQuery = () => {
  queryForm.value = {
    tableName: '',
    startRow: '',
    endRow: '',
    limit: 100,
    columns: []
  }
  selectedFamilies.value = []
  queryResult.value = {}
}

const exportResult = () => {
  const dataStr = JSON.stringify(queryResult.value.rows, null, 2)
  const blob = new Blob([dataStr], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `query_${queryForm.value.tableName}_${Date.now()}.json`
  a.click()
  URL.revokeObjectURL(url)
}

const handleAdd = () => {
  dialogTitle.value = '新增表'
  currentTable.value = {
    tableName: '',
    columnFamilies: '',
    description: '',
    dataSource: '',
    enabled: true
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑表'
  currentTable.value = { ...row }
  dialogVisible.value = true
}

const saveTable = async () => {
  const token = localStorage.getItem('token')
  try {
    if (currentTable.value.id) {
      await axios.put(`/api/tables/${currentTable.value.id}`, currentTable.value, {
        headers: { Authorization: `Bearer ${token}` }
      })
      ElMessage.success('更新成功')
    } else {
      await axios.post('/api/tables', currentTable.value, {
        headers: { Authorization: `Bearer ${token}` }
      })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchTables()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除表 ${row.tableName} 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const token = localStorage.getItem('token')
    await axios.delete(`/api/tables/${row.id}`, {
      headers: { Authorization: `Bearer ${token}` }
    })
    ElMessage.success('删除成功')
    fetchTables()
  }).catch(() => {})
}

const managePermission = (row) => {
  router.push(`/permission?tableId=${row.id}`)
}

const checkReuseQuery = () => {
  const reuseStr = sessionStorage.getItem('reuseQuery')
  if (reuseStr) {
    try {
      const reuse = JSON.parse(reuseStr)
      queryForm.value.tableName = reuse.tableName
      queryForm.value.startRow = reuse.startRow || ''
      queryForm.value.endRow = reuse.endRow || ''
      queryForm.value.limit = reuse.limit || 100
      if (reuse.columns) {
        selectedFamilies.value = reuse.columns.map(c => c.replace(':', ''))
      }
      sessionStorage.removeItem('reuseQuery')
    } catch (e) {
      console.error('解析复用参数失败', e)
    }
  }
}

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    permissionsStore.setPermissions({})
    router.push('/login')
  }
}

onMounted(() => {
  fetchTables()
  checkReuseQuery()
})
</script>

<style scoped>
.tables-container {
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
.table-card, .query-card {
  border-radius: 8px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.query-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
