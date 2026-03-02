package com.example.dataservice.model.dto;

import java.util.List;

public class QueryRequest {
    private String tableName;
    private String startRow;
    private String endRow;
    private List<String> columns; // column family:qualifier
    private Integer limit;

    // getters and setters
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public String getStartRow() { return startRow; }
    public void setStartRow(String startRow) { this.startRow = startRow; }
    public String getEndRow() { return endRow; }
    public void setEndRow(String endRow) { this.endRow = endRow; }
    public List<String> getColumns() { return columns; }
    public void setColumns(List<String> columns) { this.columns = columns; }
    public Integer getLimit() { return limit; }
    public void setLimit(Integer limit) { this.limit = limit; }
}
