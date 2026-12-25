package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {

    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @Test
    void emptyInput() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            assertTrue(processor.processSequentially(List.of(), x -> x).isEmpty());
            assertTrue(processor.processConcurrently(List.of(), x -> x, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void sequentialSuccessAndOrder() {
        List<TaskResult<Integer>> results =
                processor.processSequentially(List.of(1, 2, 3), x -> x * 10);

        assertEquals(List.of(0, 1, 2),
                results.stream().map(TaskResult::index).toList());
        assertEquals(List.of(10, 20, 30),
                results.stream().map(TaskResult::value).toList());
        assertTrue(results.stream().allMatch(TaskResult::isSuccess));
    }

    @Test
    void sequentialOneFailureKeepsOthers() {
        TaskFunction<Integer, Integer> function = x -> {
            if (x == 2) {
                throw new IllegalStateException("bad value");
            }
            return x;
        };

        List<TaskResult<Integer>> results =
                processor.processSequentially(List.of(1, 2, 3), function);

        assertEquals(3, results.size());
        assertTrue(results.get(0).isSuccess());
        assertEquals(1, results.get(0).value());

        assertFalse(results.get(1).isSuccess());
        assertInstanceOf(IllegalStateException.class, results.get(1).error());

        assertTrue(results.get(2).isSuccess());
        assertEquals(3, results.get(2).value());
    }

    @Test
    void concurrentSuccessAndOrder() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(1, 2, 3), x -> x * 10, executor);

            assertEquals(List.of(0, 1, 2),
                    results.stream().map(TaskResult::index).toList());
            assertEquals(List.of(10, 20, 30),
                    results.stream().map(TaskResult::value).toList());
            assertTrue(results.stream().allMatch(TaskResult::isSuccess));
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void orderPreservedWhenCompletionTimesDiffer() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            CountDownLatch thirdFinished = new CountDownLatch(1);

            TaskFunction<Integer, Integer> function = x -> {
                if (x == 1) {
                    thirdFinished.await();
                }
                if (x == 3) {
                    thirdFinished.countDown();
                }
                return x * 10;
            };

            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(1, 2, 3), function, executor);

            assertEquals(List.of(0, 1, 2),
                    results.stream().map(TaskResult::index).toList());
            assertEquals(List.of(10, 20, 30),
                    results.stream().map(TaskResult::value).toList());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentOneFailureKeepsOthers() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            TaskFunction<Integer, Integer> function = x -> {
                if (x == 2) {
                    throw new IllegalStateException("bad value");
                }
                return x;
            };

            List<TaskResult<Integer>> results =
                    processor.processConcurrently(List.of(1, 2, 3), function, executor);

            assertEquals(3, results.size());

            assertTrue(results.get(0).isSuccess());
            assertEquals(1, results.get(0).value());

            assertFalse(results.get(1).isSuccess());
            assertInstanceOf(IllegalStateException.class, results.get(1).error());

            assertTrue(results.get(2).isSuccess());
            assertEquals(3, results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void inputIsNotModified() throws Exception {
        List<Integer> input = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> snapshot = List.copyOf(input);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(input, x -> x + 1, executor);
            assertEquals(snapshot, input);
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void callerOwnsExecutorAndShutsItDown() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(List.of(1, 2, 3), x -> x, executor);
            assertFalse(executor.isShutdown(),
                    "BatchProcessor не должен завершать переданный executor");
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.isShutdown());
    }

    // Подготовительная часть
    @Test
    void preparatoryPartFuturesInSubmissionOrder() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Callable<Integer>> tasks = List.of(
                    () -> 10,
                    () -> 20,
                    () -> 30
            );

            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<Integer> results = new ArrayList<>();
            for (Future<Integer> future : futures) {
                results.add(future.get());
            }

            assertEquals(List.of(10, 20, 30), results);
        } finally {
            executor.shutdown();
        }
    }
}