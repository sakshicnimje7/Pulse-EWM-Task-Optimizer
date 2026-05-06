package com.pulse.ewm.controller;

import com.pulse.ewm.model.WarehouseTask;
import com.pulse.ewm.service.OptimizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class OptimizationController {

    private final OptimizationService optimizationService;

    public OptimizationController(OptimizationService optimizationService) {
        this.optimizationService = optimizationService;
    }

    @PostMapping("/optimized-queue")
    public ResponseEntity<List<WarehouseTask>> getOptimizedQueue(@RequestBody List<WarehouseTask> tasks) {
        return ResponseEntity.ok(optimizationService.optimizeQueue(tasks));
    }
}
