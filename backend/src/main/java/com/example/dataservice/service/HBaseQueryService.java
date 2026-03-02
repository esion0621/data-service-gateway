package com.example.dataservice.service;

import com.example.dataservice.model.*;
import com.example.dataservice.model.dto.QueryRequest;
import com.example.dataservice.model.dto.QueryResult;
import com.example.dataservice.repository.*;
import org.apache.hadoop.hbase.Cell;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.*;
import org.apache.hadoop.hbase.filter.PageFilter;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class HBaseQueryService {
    private final Connection hbaseConnection;
    private final TableMetaService tableMetaService;
    private final UserRepository userRepository;
    private final TablePermissionRepository permissionRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private static final Logger log = LoggerFactory.getLogger(HBaseQueryService.class);

    public HBaseQueryService(Connection hbaseConnection, 
                             TableMetaService tableMetaService,
                             UserRepository userRepository, 
                             TablePermissionRepository permissionRepository,
                             RedisTemplate<String, Object> redisTemplate) {
        this.hbaseConnection = hbaseConnection;
        this.tableMetaService = tableMetaService;
        this.userRepository = userRepository;
        this.permissionRepository = permissionRepository;
        this.redisTemplate = redisTemplate;
    }

    private void checkReadPermission(String username, String tableName) {
        log.debug("Checking permission for user: {}, table: {}", username, tableName);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        HBaseTableMeta meta = tableMetaService.findByTableName(tableName);
        if (!meta.getEnabled()) {
            throw new RuntimeException("Table is disabled");
        }
        // 管理员默认有所有权限
        boolean isAdmin = user.getRoles().stream().anyMatch(r -> r.getName().equals("ROLE_ADMIN"));
        if (isAdmin) {
            return;
        }
        // 检查用户是否有 READ 权限
        boolean hasRead = user.getRoles().stream()
                .flatMap(role -> permissionRepository.findPermissionsByRoleAndTable(role.getId(), meta.getId()).stream())
                .anyMatch(perm -> perm.equals("READ") || perm.equals("ADMIN"));
        if (!hasRead) {
            throw new RuntimeException("No READ permission for table: " + tableName);
        }
    }

    public QueryResult executeQuery(QueryRequest request, String username) throws IOException {
        // 1. 权限检查（每次必执行）
        checkReadPermission(username, request.getTableName());

        // 2. 生成缓存 key（包含用户名和表名，避免用户间干扰和跨表冲突）
        String cacheKey = "query:" + username + ":" + request.getTableName() + ":" + request.toString();

        // 3. 尝试从缓存获取
        QueryResult cached = (QueryResult) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 4. 执行实际查询
        QueryResult result = doExecuteQuery(request, username);

        // 5. 存入缓存，有效期5分钟
        redisTemplate.opsForValue().set(cacheKey, result, 5, TimeUnit.MINUTES);
        return result;
    }

    private QueryResult doExecuteQuery(QueryRequest request, String username) throws IOException {
        long start = System.currentTimeMillis();
        HBaseTableMeta meta = tableMetaService.findByTableName(request.getTableName());
        Table table = hbaseConnection.getTable(TableName.valueOf(request.getTableName()));
        Scan scan = new Scan();

        if (request.getStartRow() != null) {
            scan.withStartRow(Bytes.toBytes(request.getStartRow()));
        }
        if (request.getEndRow() != null) {
            scan.withStopRow(Bytes.toBytes(request.getEndRow()));
        }

        if (request.getColumns() != null && !request.getColumns().isEmpty()) {
            for (String col : request.getColumns()) {
                if (col.endsWith(":")) {
                    String family = col.substring(0, col.length() - 1);
                    scan.addFamily(Bytes.toBytes(family));
                } else {
                    String[] parts = col.split(":");
                    if (parts.length == 2) {
                        scan.addColumn(Bytes.toBytes(parts[0]), Bytes.toBytes(parts[1]));
                    }
                }
            }
        }

        if (request.getLimit() != null && request.getLimit() > 0) {
            scan.setFilter(new PageFilter(request.getLimit()));
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        try (ResultScanner scanner = table.getScanner(scan)) {
            int count = 0;
            for (Result result : scanner) {
                if (request.getLimit() != null && count >= request.getLimit()) break;
                Map<String, Object> rowMap = new HashMap<>();
                rowMap.put("rowKey", Bytes.toString(result.getRow()));
                for (Cell cell : result.rawCells()) {
                    String family = Bytes.toString(cell.getFamilyArray(), cell.getFamilyOffset(), cell.getFamilyLength());
                    String qualifier = Bytes.toString(cell.getQualifierArray(), cell.getQualifierOffset(), cell.getQualifierLength());
                    String value = Bytes.toString(cell.getValueArray(), cell.getValueOffset(), cell.getValueLength());
                    rowMap.put(family + ":" + qualifier, value);
                }
                rows.add(rowMap);
                count++;
            }
        }

        QueryResult result = new QueryResult();
        result.setRows(rows);
        result.setDataSource(meta.getDataSource());
        result.setTotalRows(rows.size());
        result.setElapsedMs(System.currentTimeMillis() - start);
        return result;
    }
}
