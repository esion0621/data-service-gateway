package com.example.dataservice.model.dto;

import java.util.List;
import java.util.Map;

public class QueryResult {
    private List<Map<String, Object>> rows;
    private String dataSource; // lineage info
    private long totalRows;
    private long elapsedMs;

    // getters and setters
    public List<Map<String, Object>> getRows() { return rows; }
    public void setRows(List<Map<String, Object>> rows) { this.rows = rows; }
    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    public long getTotalRows() { return totalRows; }
    public void setTotalRows(long totalRows) { this.totalRows = totalRows; }
    public long getElapsedMs() { return elapsedMs; }
    public void setElapsedMs(long elapsedMs) { this.elapsedMs = elapsedMs; }
}
