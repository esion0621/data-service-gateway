package com.example.dataservice.service;

import com.example.dataservice.model.HBaseTableMeta;
import com.example.dataservice.model.Role;
import com.example.dataservice.model.TablePermission;
import com.example.dataservice.model.TablePermissionId;
import com.example.dataservice.model.dto.TablePermissionRequest;
import com.example.dataservice.repository.TablePermissionRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;

@Service
public class PermissionService {
    private final TablePermissionRepository permissionRepository;
    private final TableMetaService tableMetaService;
    private final RoleService roleService;
    private final RedisTemplate<String, Object> redisTemplate;

    public PermissionService(TablePermissionRepository permissionRepository,
                             TableMetaService tableMetaService,
                             RoleService roleService,
                             RedisTemplate<String, Object> redisTemplate) {
        this.permissionRepository = permissionRepository;
        this.tableMetaService = tableMetaService;
        this.roleService = roleService;
        this.redisTemplate = redisTemplate;
    }

    public List<TablePermission> getPermissionsByTable(Long tableId) {
        return permissionRepository.findByTableId(tableId);
    }

    @Transactional
    public void updateTablePermissions(Long tableId, List<TablePermissionRequest.RolePermission> rolePermissions) {
        // 先删除该表的所有权限
        permissionRepository.deleteByTableId(tableId);
        // 获取 Table 实体（用于关联）
        HBaseTableMeta table = tableMetaService.findById(tableId);
        for (TablePermissionRequest.RolePermission rp : rolePermissions) {
            // 获取 Role 实体
            Role role = roleService.findById(rp.getRoleId());
            for (String perm : rp.getPermissions()) {
                TablePermissionId id = new TablePermissionId(rp.getRoleId(), tableId, perm);
                TablePermission tp = new TablePermission();
                tp.setId(id);
                tp.setRole(role);      
                tp.setTable(table);    
                permissionRepository.save(tp);
            }
        }

        // 清除该表相关的所有查询缓存
        String pattern = "query:*:" + table.getTableName() + ":*";
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
