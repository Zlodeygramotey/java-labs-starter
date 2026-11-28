package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TaskFileLoader {
    public static final String HEADER = "id;title;category;estimatedHours;status";
    private static final int FIELD_COUNT = 5;

    public LoadResult load(Path path) {
        List<String> lines;

        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        if (lines.isEmpty()) {
            throw new DataLoadingException("Empty file: " + path);
        }

        String header = stripBom(lines.get(0));
        if (!HEADER.equals(header)) {
            throw new DataLoadingException(
                    "Invalid header in " + path + ": expected '" + HEADER + "', got '" + header + "'"
            );
        }

        List<Task> tasks = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }

            int lineNumber = i + 1;
            Task task = parseRow(line, lineNumber, errors);
            if (task != null) {
                tasks.add(task);
            }
        }

        return new LoadResult(tasks, errors);
    }

    private Task parseRow(String line, int lineNumber, List<ValidationError> errors) {
        String[] parts = line.split(";", -1);

        if (parts.length != FIELD_COUNT) {
            errors.add(new ValidationError(
                    lineNumber,
                    "row",
                    "Expected " + FIELD_COUNT + " fields, got " + parts.length
            ));
            return null;
        }

        String id = parts[0].trim();
        String title = parts[1].trim();
        String category = parts[2].trim();
        String hoursText = parts[3].trim();
        String statusText = parts[4].trim();

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "Field must not be empty"));
            return null;
        }
        if (title.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "title", "Field must not be empty"));
            return null;
        }
        if (category.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "category", "Field must not be empty"));
            return null;
        }

        int estimatedHours;
        try {
            estimatedHours = Integer.parseInt(hoursText);
        } catch (NumberFormatException e) {
            errors.add(new ValidationError(
                    lineNumber,
                    "estimatedHours",
                    "Invalid number: " + hoursText
            ));
            return null;
        }

        if (estimatedHours <= 0) {
            errors.add(new ValidationError(
                    lineNumber,
                    "estimatedHours",
                    "Value must be positive: " + estimatedHours
            ));
            return null;
        }

        TaskStatus status;
        try {
            status = TaskStatus.valueOf(statusText);
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(
                    lineNumber,
                    "status",
                    "Unknown status: " + statusText
            ));
            return null;
        }

        return new Task(id, title, category, estimatedHours, status);
    }

    private String stripBom(String value) {
        if (!value.isEmpty() && value.charAt(0) == '\uFEFF') {
            return value.substring(1);
        }
        return value;
    }
}