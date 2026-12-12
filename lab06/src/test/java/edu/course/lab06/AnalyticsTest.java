package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AnalyticsTest {

    @Test
    void countsTasksByStatus() {
        List<ProjectTask> tasks = List.of(
                task(1, TaskStatus.NEW, "backend", 5),
                task(2, TaskStatus.DONE, "frontend", 3),
                task(3, TaskStatus.NEW, "backend", 7)
        );

        Map<TaskStatus, Integer> counts = Analytics.countTasksByStatus(tasks);

        assertEquals(2, counts.get(TaskStatus.NEW));
        assertEquals(1, counts.get(TaskStatus.DONE));
        assertFalse(counts.containsKey(TaskStatus.IN_PROGRESS));
    }

    @Test
    void uniqueCategoriesPreserveFirstSeenOrder() {
        List<ProjectTask> tasks = List.of(
                task(1, TaskStatus.NEW, "backend", 5),
                task(2, TaskStatus.DONE, "frontend", 3),
                task(3, TaskStatus.NEW, "backend", 7)
        );

        Set<String> categories = Analytics.uniqueCategories(tasks);

        assertEquals(List.of("backend", "frontend"), new ArrayList<>(categories));
    }

    @Test
    void sortsTasksByEffortThenIdWithoutChangingSource() {
        List<ProjectTask> tasks = new ArrayList<>(List.of(
                task(3, TaskStatus.NEW, "a", 5),
                task(1, TaskStatus.NEW, "a", 5),
                task(2, TaskStatus.NEW, "a", 1)
        ));

        List<ProjectTask> sorted = Analytics.sortedTasksByEffortAndId(tasks);

        assertEquals(List.of(2L, 1L, 3L), taskIds(sorted));
        assertEquals(List.of(3L, 1L, 2L), taskIds(tasks));
    }

    @Test
    void countsObservationsByStatus() {
        List<Observation> observations = List.of(
                observation(1, ObservationStatus.NEW, "sensor-a", 4),
                observation(2, ObservationStatus.PROCESSED, "sensor-b", 2),
                observation(3, ObservationStatus.NEW, "sensor-a", 6)
        );

        Map<ObservationStatus, Integer> counts = Analytics.countObservationsByStatus(observations);

        assertEquals(2, counts.get(ObservationStatus.NEW));
        assertEquals(1, counts.get(ObservationStatus.PROCESSED));
        assertFalse(counts.containsKey(ObservationStatus.REJECTED));
    }

    @Test
    void uniqueSourcesPreserveFirstSeenOrder() {
        List<Observation> observations = List.of(
                observation(1, ObservationStatus.NEW, "sensor-a", 4),
                observation(2, ObservationStatus.PROCESSED, "sensor-b", 2),
                observation(3, ObservationStatus.NEW, "sensor-a", 6)
        );

        Set<String> sources = Analytics.uniqueSources(observations);

        assertEquals(List.of("sensor-a", "sensor-b"), new ArrayList<>(sources));
    }

    @Test
    void sortsObservationsByFeatureCountThenIdWithoutChangingSource() {
        List<Observation> observations = new ArrayList<>(List.of(
                observation(3, ObservationStatus.NEW, "a", 5),
                observation(1, ObservationStatus.NEW, "a", 5),
                observation(2, ObservationStatus.NEW, "a", 1)
        ));

        List<Observation> sorted = Analytics.sortedObservationsByFeatureCountAndId(observations);

        assertEquals(List.of(2L, 1L, 3L), observationIds(sorted));
        assertEquals(List.of(3L, 1L, 2L), observationIds(observations));
    }

    private static ProjectTask task(long id, TaskStatus status, String category, int effort) {
        return new ProjectTask(id, "task-" + id, status, category, effort);
    }

    private static Observation observation(long id, ObservationStatus status, String source, int featureCount) {
        return new Observation(id, "observation-" + id, status, source, featureCount);
    }

    private static List<Long> taskIds(List<ProjectTask> tasks) {
        List<Long> ids = new ArrayList<>();
        for (ProjectTask task : tasks) {
            ids.add(task.getId());
        }
        return ids;
    }

    private static List<Long> observationIds(List<Observation> observations) {
        List<Long> ids = new ArrayList<>();
        for (Observation observation : observations) {
            ids.add(observation.getId());
        }
        return ids;
    }
}