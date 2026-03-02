package com.example.dataservice.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class TablePermissionId implements Serializable {
    private Long roleId;
    private Long tableId;
    private String permission;

    public TablePermissionId() {}

    public TablePermissionId(Long roleId, Long tableId, String permission) {
        this.roleId = roleId;
        this.tableId = tableId;
        this.permission = permission;
    }

    // getters and setters
    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }
    public Long getTableId() { return tableId; }
    public void setTableId(Long tableId) { this.tableId = tableId; }
    public String getPermission() { return permission; }
    public void setPermission(String permission) { this.permission = permission; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TablePermissionId that = (TablePermissionId) o;
        return Objects.equals(roleId, that.roleId) &&
               Objects.equals(tableId, that.tableId) &&
               Objects.equals(permission, that.permission);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roleId, tableId, permission);
    }
}
