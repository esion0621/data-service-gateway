package com.example.dataservice.service;

import com.example.dataservice.model.QueryHistory;
import com.example.dataservice.model.dto.QueryRequest;
import com.example.dataservice.repository.QueryHistoryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class QueryHistoryService {
    private final QueryHistoryRepository historyRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QueryHistoryService(QueryHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public void saveQueryHistory(String username, QueryRequest request, long resultSize, long elapsedMs) {
        QueryHistory history = new QueryHistory();
        history.setUsername(username);
        history.setTableName(request.getTableName());
        try {
            String paramsJson = objectMapper.writeValueAsString(request);
            history.setQueryParams(paramsJson);
        } catch (Exception e) {
            history.setQueryParams(request.toString());
        }
        history.setResultSize((long) resultSize);
        history.setElapsedMs(elapsedMs);
        history.setQueryTime(LocalDateTime.now());
        historyRepository.save(history);
    }

    public Page<QueryHistory> getUserHistory(String username, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "queryTime"));
        return historyRepository.findByUsernameOrderByQueryTimeDesc(username, pageable);
    }

    public Page<QueryHistory> getAllHistory(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "queryTime"));
        return historyRepository.findAll(pageable);
    }
}
