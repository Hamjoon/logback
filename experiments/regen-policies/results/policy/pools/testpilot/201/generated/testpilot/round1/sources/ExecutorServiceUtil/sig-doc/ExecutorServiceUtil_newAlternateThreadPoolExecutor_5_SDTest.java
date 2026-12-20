package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.CancellationException;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SDTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        ExecutorService executor = null;
        try {
            // obtain the executor
            executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
            assertNotNull("Executor must not be null", executor);

            // submit a simple task and verify it runs to completion
            Future<String> future = executor.submit(() -> "logback");
            assertEquals("logback", future.get(5, TimeUnit.SECONDS));

            // submit a second task that sleeps briefly to ensure the executor can handle more than one task
            Future<Long> sleepFuture = executor.submit(() -> {
                Thread.sleep(200);
                return Thread.currentThread().getId();
            });
            Long threadId = sleepFuture.get(5, TimeUnit.SECONDS);
            assertNotNull("Thread id must not be null", threadId);

        } finally {
            if (executor != null) {
                // orderly shutdown and verify termination
                executor.shutdown();
                boolean terminated = executor.awaitTermination(5, TimeUnit.SECONDS);
                assertTrue("Executor should terminate within timeout", terminated);
            }
        }
    }
}
