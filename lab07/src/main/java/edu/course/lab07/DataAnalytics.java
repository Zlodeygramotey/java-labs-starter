package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {

    private static String normalize(String s) {
        return s.trim().toLowerCase();
    }

    public List<Task> filterByStatus(List<Task> tasks, String status) {
        return tasks.stream()
                .filter(t -> t.status().equals(status))
                .toList();
    }

    public List<String> normalizedCategories(List<Task> tasks) {
        return tasks.stream()
                .map(t -> normalize(t.category()))
                .distinct()
                .sorted()
                .toList();
    }

    public Map<String, Long> countByCategory(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> normalize(t.category()),
                        Collectors.counting()));
    }

    public Optional<Task> maxLaboriousness(List<Task> tasks) {
        return tasks.stream()
                .max(Comparator.comparingInt(Task::laboriousness));
    }

    public List<Task> sortedByTwoKeys(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator
                        .comparing(Task::status)
                        .thenComparing(Task::title))
                .toList();
    }

    public Map<String, Double> averageLaboriousnessByCategory(List<Task> tasks) {
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        t -> normalize(t.category()),
                        Collectors.averagingInt(Task::laboriousness)));
    }
}