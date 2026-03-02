package com.example.dataservice.service;

import com.example.dataservice.model.HBaseTableMeta;
import com.example.dataservice.repository.HBaseTableMetaRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TableMetaService {
    private final HBaseTableMetaRepository repository;

    public TableMetaService(HBaseTableMetaRepository repository) {
        this.repository = repository;
    }

    public List<HBaseTableMeta> findAll() {
        return repository.findAll();
    }

    public HBaseTableMeta findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Table not found"));
    }

    public HBaseTableMeta findByTableName(String tableName) {
        return repository.findByTableName(tableName).orElseThrow(() -> new RuntimeException("Table not found"));
    }

    public HBaseTableMeta save(HBaseTableMeta meta) {
        return repository.save(meta);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
