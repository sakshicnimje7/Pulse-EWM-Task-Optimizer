package com.pulse.ewm.service;

import com.pulse.ewm.model.WarehouseTask;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OptimizationServiceMockTest {

    private final OptimizationService optimizationService = new OptimizationService();

    @Test
    void shouldOptimizeFiftyWarehouseTasksAndPrintOptimizedPath() {
        List<WarehouseTask> tasks = generateMockTasks(50);

        double baselineTotalDistance = tasks.stream()
                .mapToDouble(WarehouseTask::getDistanceToBin)
                .sum();

        List<WarehouseTask> optimized = optimizationService.optimizeQueue(tasks);

        assertEquals(50, optimized.size());
        assertTrue(isSortedByPriorityScore(optimized));

        int firstN = 10;
        double weightedDistanceBefore = computeFrontLoadedPriorityScore(tasks, firstN);
        double weightedDistanceAfter = computeFrontLoadedPriorityScore(optimized, firstN);

        double efficiencyGainPercent = ((weightedDistanceAfter - weightedDistanceBefore) / weightedDistanceBefore) * 100.0;

        assertTrue(weightedDistanceAfter >= weightedDistanceBefore);

        printOptimizedPath(optimized, baselineTotalDistance, weightedDistanceBefore, weightedDistanceAfter, efficiencyGainPercent);
    }

    private List<WarehouseTask> generateMockTasks(int count) {
        Random random = new Random(2026);
        List<WarehouseTask> tasks = new ArrayList<>(count);

        for (int i = 1; i <= count; i++) {
            double distance = 0.5 + (49.5 * random.nextDouble());
            double urgency = 1 + (9 * random.nextDouble());
            WarehouseTask task = new WarehouseTask(
                    String.format(Locale.ROOT, "WT-%03d", i),
                    "1710",
                    String.format(Locale.ROOT, "SRC-%03d", random.nextInt(200)),
                    String.format(Locale.ROOT, "DST-%03d", random.nextInt(200)),
                    distance,
                    urgency
            );
            tasks.add(task);
        }

        return tasks;
    }

    private boolean isSortedByPriorityScore(List<WarehouseTask> tasks) {
        for (int i = 1; i < tasks.size(); i++) {
            if (tasks.get(i).getPriorityScore() > tasks.get(i - 1).getPriorityScore()) {
                return false;
            }
        }
        return true;
    }

    private double computeFrontLoadedPriorityScore(List<WarehouseTask> tasks, int firstN) {
        double total = 0.0;
        int limit = Math.min(firstN, tasks.size());
        for (int i = 0; i < limit; i++) {
            WarehouseTask task = tasks.get(i);
            total += task.getPriorityScore();
        }
        return total;
    }

    private void printOptimizedPath(List<WarehouseTask> optimized,
                                    double baselineTotalDistance,
                                    double weightedDistanceBefore,
                                    double weightedDistanceAfter,
                                    double efficiencyGainPercent) {
        System.out.println("\n=== Optimized Path (Top 15 of 50 tasks) ===");
        for (int i = 0; i < Math.min(15, optimized.size()); i++) {
            WarehouseTask t = optimized.get(i);
            System.out.printf(Locale.ROOT,
                    "%02d. %s | %s -> %s | dist=%.2f | urgency=%.2f | score=%.4f%n",
                    i + 1,
                    t.getWarehouseTaskId(),
                    t.getSourceStorageBin(),
                    t.getDestinationStorageBin(),
                    t.getDistanceToBin(),
                    t.getUrgency(),
                    t.getPriorityScore());
        }

        System.out.printf(Locale.ROOT, "Total raw distance (unordered): %.2f%n", baselineTotalDistance);
        System.out.printf(Locale.ROOT, "Top-10 priority throughput before optimization: %.4f%n", weightedDistanceBefore);
        System.out.printf(Locale.ROOT, "Top-10 priority throughput after optimization: %.4f%n", weightedDistanceAfter);
        System.out.printf(Locale.ROOT, "Estimated efficiency gain (priority throughput): %.2f%%%n", efficiencyGainPercent);
    }
}
