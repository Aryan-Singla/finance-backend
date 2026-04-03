package com.zorvyn.finance.service;

import com.zorvyn.finance.model.RecordType;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class DashboardService {

    private final FinancialRecordRepository recordRepository;
    private final RecordService recordService;

    public DashboardService(FinancialRecordRepository recordRepository, RecordService recordService) {
        this.recordRepository = recordRepository;
        this.recordService = recordService;
    }

    public Map<String, Object> getSummary() {
        BigDecimal totalIncome = recordRepository.sumByType(RecordType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(RecordType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalIncome", totalIncome);
        summary.put("totalExpenses", totalExpenses);
        summary.put("netBalance", netBalance);
        return summary;
    }

    public List<Map<String, Object>> getCategoryTotals() {
        List<Object[]> raw = recordRepository.findCategoryTotals();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : raw) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("category", row[0]);
            entry.put("type", row[1]);
            entry.put("total", row[2]);
            result.add(entry);
        }
        return result;
    }

    public List<Map<String, Object>> getMonthlyTrends() {
        List<Object[]> raw = recordRepository.findMonthlyTrends();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : raw) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("month", row[0]);
            entry.put("type", row[1]);
            entry.put("total", row[2]);
            result.add(entry);
        }
        return result;
    }

    public List<Object> getRecentActivity() {
        var pageable = PageRequest.of(0, 10);
        return recordRepository.findRecentActivity(pageable)
                .stream()
                .map(r -> (Object) recordService.toResponse(r))
                .toList();
    }
}
