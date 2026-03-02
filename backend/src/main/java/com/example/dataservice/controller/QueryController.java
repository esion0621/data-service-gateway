package com.example.dataservice.controller;

import com.example.dataservice.model.dto.QueryRequest;
import com.example.dataservice.model.dto.QueryResult;
import com.example.dataservice.service.HBaseQueryService;
import com.example.dataservice.service.QueryHistoryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;

@RestController
@RequestMapping("/api/query")
public class QueryController {
    private final HBaseQueryService queryService;
    private final QueryHistoryService queryHistoryService;

    public QueryController(HBaseQueryService queryService, QueryHistoryService queryHistoryService) {
        this.queryService = queryService;
        this.queryHistoryService = queryHistoryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ANALYST') or hasRole('VIEWER')")
    public QueryResult query(@RequestBody QueryRequest request) throws IOException {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = userDetails.getUsername();
        QueryResult result = queryService.executeQuery(request, username);
        queryHistoryService.saveQueryHistory(username, request, result.getTotalRows(), result.getElapsedMs());
        return result;
    }
}
