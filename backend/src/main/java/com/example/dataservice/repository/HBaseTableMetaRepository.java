package com.example.dataservice.repository;

import com.example.dataservice.model.HBaseTableMeta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface HBaseTableMetaRepository extends JpaRepository<HBaseTableMeta, Long> {
    Optional<HBaseTableMeta> findByTableName(String tableName);
}
