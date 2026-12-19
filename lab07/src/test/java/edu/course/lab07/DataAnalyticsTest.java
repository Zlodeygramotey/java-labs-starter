package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void filter_onEmpty_returnsEmpty() {
        assertTrue(analytics.filterByStatus(List.of(), "DONE").isEmpty());
    }

    @Test
    void normalizedCategories_onEmpty_returnsEmpty() {
        assertTrue(analytics.normalizedCategories(List.of()).isEmpty());
    }

    @Test
    void countByCategory_onEmpty_returnsEmptyMap() {
        assertTrue(analytics.countByCategory(List.of()).isEmpty());
    }

    @Test
    void filter_onSingleElement_returnsIt() {
        Task t = new Task("T1", "DONE", "backend", 5);
        List<Task> result = analytics.filterByStatus(List.of(t), "DONE");
        assertEquals(1, result.size());
        assertEquals(t, result.get(0));
    }

    @Test
    void filter_multipleStatuses() {
        List<Task> tasks = List.of(
                new Task("A", "DONE", "backend", 3),
                new Task("B", "OPEN", "backend", 5),
                new Task("C", "DONE", "frontend", 2)
        );
        assertEquals(2, analytics.filterByStatus(tasks, "DONE").size());
    }

    @Test
    void normalizedCategories_normalizesAndSorts() {
        List<Task> tasks = List.of(
                new Task("A", "OPEN", " Backend ", 1),
                new Task("B", "OPEN", "FRONTEND", 1),
                new Task("C", "OPEN", "backend", 1)
        );
        assertEquals(List.of("backend", "frontend"),
                analytics.normalizedCategories(tasks));
    }

    @Test
    void countByCategory_countsMultipleGroups() {
        List<Task> tasks = List.of(
                new Task("A", "OPEN", "backend", 1),
                new Task("B", "OPEN", "frontend", 1),
                new Task("C", "OPEN", "backend", 1),
                new Task("D", "DONE", " FRONTEND ", 1)
        );
        Map<String, Long> counts = analytics.countByCategory(tasks);
        assertEquals(2L, counts.get("backend"));
        assertEquals(2L, counts.get("frontend"));
        assertEquals(2, counts.size());
    }

    @Test
    void max_onEmpty_returnsEmptyOptional() {
        Optional<Task> max = analytics.maxLaboriousness(List.of());
        assertTrue(max.isEmpty());
    }

    @Test
    void max_returnsLargest() {
        Task big = new Task("Big", "OPEN", "x", 100);
        List<Task> tasks = List.of(
                new Task("Small", "OPEN", "x", 1),
                big,
                new Task("Medium", "OPEN", "x", 50)
        );
        Optional<Task> max = analytics.maxLaboriousness(tasks);
        assertTrue(max.isPresent());
        assertEquals(big, max.orElseThrow());
    }

    @Test
    void sortedByTwoKeys_breaksTiesBySecondKey() {
        List<Task> tasks = List.of(
                new Task("Z", "A", "x", 1),
                new Task("B", "A", "x", 1),
                new Task("A", "B", "x", 1)
        );
        List<Task> sorted = analytics.sortedByTwoKeys(tasks);
        assertEquals(List.of("B", "Z", "A"),
                sorted.stream().map(Task::title).toList());
    }

    @Test
    void averageLaboriousnessByCategory_averagesPerGroup() {
        List<Task> tasks = List.of(
                new Task("A", "OPEN", "backend", 2),
                new Task("B", "OPEN", "backend", 4),
                new Task("C", "OPEN", "frontend", 7)
        );
        Map<String, Double> avg = analytics.averageLaboriousnessByCategory(tasks);
        assertEquals(3.0, avg.get("backend"));
        assertEquals(7.0, avg.get("frontend"));
    }

    @Test
    void allOperations_doNotMutateInput() {
        List<Task> tasks = new ArrayList<>(List.of(
                new Task("A", "OPEN", "backend", 1),
                new Task("B", "DONE", "frontend", 2)
        ));
        List<Task> copy = new ArrayList<>(tasks);

        analytics.filterByStatus(tasks, "DONE");
        analytics.normalizedCategories(tasks);
        analytics.countByCategory(tasks);
        analytics.maxLaboriousness(tasks);
        analytics.sortedByTwoKeys(tasks);
        analytics.averageLaboriousnessByCategory(tasks);

        assertEquals(copy, tasks);
    }
}