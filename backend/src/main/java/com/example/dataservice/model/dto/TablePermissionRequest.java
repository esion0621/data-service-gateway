package com.example.dataservice.model.dto;

import java.util.List;

public class TablePermissionRequest {
    private Long tableId;
    private List<RolePermission> rolePermissions;

    // getters and setters
    public Long getTableId() { return tableId; }
    public void setTableId(Long tableId) { this.tableId = tableId; }
    public List<RolePermission> getRolePermissions() { return rolePermissions; }
    public void setRolePermissions(List<RolePermission> rolePermissions) { this.rolePermissions = rolePermissions; }

    public static class RolePermission {
        private Long roleId;
        private List<String> permissions;

        public Long getRoleId() { return roleId; }
        public void setRoleId(Long roleId) { this.roleId = roleId; }
        public List<String> getPermissions() { return permissions; }
        public void setPermissions(List<String> permissions) { this.permissions = permissions; }
    }
}
