package edu.course.lab06;

import java.util.Objects;

public class Observation {
    private final long id;
    private final String title;
    private final ObservationStatus status;
    private final String source;
    private final int featureCount;

    public Observation(long id, String title, ObservationStatus status, String source, int featureCount) {
        this.id = id;
        this.title = Objects.requireNonNull(title, "title");
        this.status = Objects.requireNonNull(status, "status");
        this.source = Objects.requireNonNull(source, "source");
        this.featureCount = featureCount;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public ObservationStatus getStatus() {
        return status;
    }

    public String getSource() {
        return source;
    }

    public int getFeatureCount() {
        return featureCount;
    }
}