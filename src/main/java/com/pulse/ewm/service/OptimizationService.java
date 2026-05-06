package com.pulse.ewm.service;

import com.pulse.ewm.model.WarehouseTask;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class OptimizationService {

    public List<WarehouseTask> optimizeQueue(List<WarehouseTask> tasks) {
        return tasks.stream()
                .sorted(Comparator
                        .comparingDouble(WarehouseTask::getPriorityScore)
                        .reversed()
                        .thenComparingDouble(WarehouseTask::getDistanceToBin)
                        .thenComparing(WarehouseTask::getWarehouseTaskId, Comparator.nullsLast(String::compareTo)))
                .toList();
    }
}
