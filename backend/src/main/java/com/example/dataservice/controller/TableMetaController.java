package com.example.dataservice.controller;

import com.example.dataservice.model.HBaseTableMeta;
import com.example.dataservice.service.TableMetaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableMetaController {
    private final TableMetaService tableMetaService;

    public TableMetaController(TableMetaService tableMetaService) {
        this.tableMetaService = tableMetaService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public List<HBaseTableMeta> getAllTables() {
        return tableMetaService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST')")
    public HBaseTableMeta getTable(@PathVariable Long id) {
        return tableMetaService.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public HBaseTableMeta createTable(@RequestBody HBaseTableMeta meta) {
        return tableMetaService.save(meta);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public HBaseTableMeta updateTable(@PathVariable Long id, @RequestBody HBaseTableMeta meta) {
        meta.setId(id);
        return tableMetaService.save(meta);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteTable(@PathVariable Long id) {
        tableMetaService.delete(id);
    }
}
