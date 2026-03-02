package com.example.dataservice.repository;

import com.example.dataservice.model.TablePermission;
import com.example.dataservice.model.TablePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TablePermissionRepository extends JpaRepository<TablePermission, TablePermissionId> {
    List<TablePermission> findByTableId(Long tableId);
    List<TablePermission> findByRoleId(Long roleId);
    
    @Query("SELECT tp FROM TablePermission tp WHERE tp.id.roleId IN (SELECT r.id FROM User u JOIN u.roles r WHERE u.id = :userId)")
    List<TablePermission> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT tp.id.permission FROM TablePermission tp WHERE tp.id.roleId = :roleId AND tp.id.tableId = :tableId")
    List<String> findPermissionsByRoleAndTable(@Param("roleId") Long roleId, @Param("tableId") Long tableId);
    
    void deleteByTableId(Long tableId);
}
