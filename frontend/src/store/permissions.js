import { reactive } from 'vue'

export const permissionsStore = reactive({
  isAdmin: false,
  tablePermissions: {}, 
  setPermissions(data) {
    if (data.__isAdmin) {
      this.isAdmin = true
      this.tablePermissions = {}
    } else {
      this.isAdmin = false
      this.tablePermissions = data
    }
  },
  hasTablePermission(tableName, perm) {
    if (this.isAdmin) return true
    const perms = this.tablePermissions[tableName]
    return perms && perms.includes(perm)
  }
})
