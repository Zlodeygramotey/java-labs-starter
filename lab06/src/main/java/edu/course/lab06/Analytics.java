package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Analytics {
    private Analytics() {
    }

    public static Map<TaskStatus, Integer> countTasksByStatus(List<ProjectTask> tasks) {
        Map<TaskStatus, Integer> counts = new EnumMap<>(TaskStatus.class);
        for (ProjectTask task : tasks) {
            TaskStatus status = task.getStatus();
            counts.put(status, counts.getOrDefault(status, 0) + 1);
        }
        return counts;
    }

    public static Set<String> uniqueCategories(List<ProjectTask> tasks) {
        Set<String> categories = new LinkedHashSet<>();
        for (ProjectTask task : tasks) {
            categories.add(task.getCategory());
        }
        return categories;
    }

    public static List<ProjectTask> sortedTasksByEffortAndId(List<ProjectTask> tasks) {
        List<ProjectTask> result = new ArrayList<>(tasks);
        result.sort(Comparator.comparingInt(ProjectTask::getEffort)
                .thenComparingLong(ProjectTask::getId));
        return result;
    }

    public static Map<ObservationStatus, Integer> countObservationsByStatus(List<Observation> observations) {
        Map<ObservationStatus, Integer> counts = new EnumMap<>(ObservationStatus.class);
        for (Observation observation : observations) {
            ObservationStatus status = observation.getStatus();
            counts.put(status, counts.getOrDefault(status, 0) + 1);
        }
        return counts;
    }

    public static Set<String> uniqueSources(List<Observation> observations) {
        Set<String> sources = new LinkedHashSet<>();
        for (Observation observation : observations) {
            sources.add(observation.getSource());
        }
        return sources;
    }

    public static List<Observation> sortedObservationsByFeatureCountAndId(List<Observation> observations) {
        List<Observation> result = new ArrayList<>(observations);
        result.sort(Comparator.comparingInt(Observation::getFeatureCount)
                .thenComparingLong(Observation::getId));
        return result;
    }
}