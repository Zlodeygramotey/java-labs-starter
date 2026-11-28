package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskFileLoaderTest {

    @TempDir
    Path tempDir;

    private Path writeFile(List<String> lines) throws IOException {
        Path file = tempDir.resolve("tasks.txt");
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void loadsValidFile() throws IOException {
        Path file = writeFile(List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;READY",
                "T-102;Write docs;docs;3;DONE"
        ));

        LoadResult result = new TaskFileLoader().load(file);

        assertEquals(2, result.getTasks().size());
        assertTrue(result.getErrors().isEmpty());

        Task first = result.getTasks().get(0);
        assertEquals("T-101", first.getId());
        assertEquals("Prepare release", first.getTitle());
        assertEquals("backend", first.getCategory());
        assertEquals(8, first.getEstimatedHours());
        assertEquals(TaskStatus.READY, first.getStatus());
    }

    @Test
    void loadsUnicodeText() throws IOException {
        Path file = writeFile(List.of(
                "id;title;category;estimatedHours;status",
                "T-201;Подготовить релиз;бэкенд;8;READY"
        ));

        LoadResult result = new TaskFileLoader().load(file);

        assertEquals(1, result.getTasks().size());
        assertTrue(result.getErrors().isEmpty());
        assertEquals("Подготовить релиз", result.getTasks().get(0).getTitle());
        assertEquals("бэкенд", result.getTasks().get(0).getCategory());
    }

    @Test
    void reportsEmptyField() throws IOException {
        Path file = writeFile(List.of(
                "id;title;category;estimatedHours;status",
                "T-101;;backend;8;READY"
        ));

        LoadResult result = new TaskFileLoader().load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());

        ValidationError error = result.getErrors().get(0);
        assertEquals(2, error.getLineNumber());
        assertEquals("title", error.getField());
    }

    @Test
    void reportsInvalidNumber() throws IOException {
        Path file = writeFile(List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;eight;READY"
        ));

        LoadResult result = new TaskFileLoader().load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void reportsUnknownStatus() throws IOException {
        Path file = writeFile(List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;UNKNOWN"
        ));

        LoadResult result = new TaskFileLoader().load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("status", result.getErrors().get(0).getField());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void reportsWrongColumnCount() throws IOException {
        Path file = writeFile(List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8"
        ));

        LoadResult result = new TaskFileLoader().load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("row", result.getErrors().get(0).getField());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void keepsValidRowsAndCollectsErrors() throws IOException {
        Path file = writeFile(List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;READY",
                "T-102;Bad row;backend;bad;READY",
                "T-103;Write docs;docs;3;DONE"
        ));

        LoadResult result = new TaskFileLoader().load(file);

        assertEquals(2, result.getTasks().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
    }

    @Test
    void missingFileThrowsDataLoadingExceptionWithCause() {
        Path missing = tempDir.resolve("missing.txt");

        DataLoadingException exception = assertThrows(
                DataLoadingException.class,
                () -> new TaskFileLoader().load(missing)
        );

        assertInstanceOf(IOException.class, exception.getCause());
    }
}