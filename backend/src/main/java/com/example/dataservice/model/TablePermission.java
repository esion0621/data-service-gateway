package com.example.dataservice.model;

import jakarta.persistence.*;

@Entity
@Table(name = "table_permission")
public class TablePermission {
    @EmbeddedId
    private TablePermissionId id;

    @ManyToOne
    @MapsId("roleId") 
    @JoinColumn(name = "role_id")
    private Role role;

    @ManyToOne
    @MapsId("tableId") 
    @JoinColumn(name = "table_id")
    private HBaseTableMeta table;


    public TablePermission() {}

    // getters and setters
    public TablePermissionId getId() { return id; }
    public void setId(TablePermissionId id) { this.id = id; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public HBaseTableMeta getTable() { return table; }
    public void setTable(HBaseTableMeta table) { this.table = table; }
}
