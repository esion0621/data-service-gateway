package com.example.dataservice.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "hbase_table_meta")
public class HBaseTableMeta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_name", unique = true, nullable = false)
    private String tableName;

    @Column(name = "column_families", nullable = false)
    private String columnFamilies; // comma separated

    private String description;

    @Column(name = "data_source")
    private String dataSource;

    private Boolean enabled = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public String getColumnFamilies() { return columnFamilies; }
    public void setColumnFamilies(String columnFamilies) { this.columnFamilies = columnFamilies; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
