package com.example.dataservice.controller;

import com.example.dataservice.model.TablePermission;
import com.example.dataservice.model.dto.TablePermissionRequest;
import com.example.dataservice.service.PermissionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/permissions")
@PreAuthorize("hasRole('ADMIN')")
public class PermissionController {
    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping("/table/{tableId}")
    public List<TablePermission> getTablePermissions(@PathVariable Long tableId) {
        return permissionService.getPermissionsByTable(tableId);
    }

    @PostMapping("/table/{tableId}")
    public void updateTablePermissions(@PathVariable Long tableId, @RequestBody TablePermissionRequest request) {
        request.setTableId(tableId);
        permissionService.updateTablePermissions(tableId, request.getRolePermissions());
    }
}
