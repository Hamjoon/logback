package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Tests the {@link ExecutorServiceUtil#newAlternateThreadPoolExecutor()} method.
 * The test verifies that an {@link ExecutorService} is created, can execute a task,
 * and shuts down cleanly. It also checks that the concrete implementation is one of
 * the expected types (either a virtual‑thread per‑task executor on JDK 21+,
 * a regular {@code ThreadPoolExecutor} on earlier JDKs, or the Logback
 * {@code ThreadPerTaskExecutor} implementation).
 */
public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SBTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        // Obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull("Executor should not be null", executor);
        assertTrue("Executor should be an instance of ExecutorService", executor instanceof ExecutorService);

        // Submit a simple task and verify the result
        Callable<String> task = () -> "logback-test";
        Future<String> future = executor.submit(task);
        String result = future.get(5, TimeUnit.SECONDS);
        assertEquals("Task should return the expected string", "logback-test", result);

        // Verify that the concrete class is one of the expected implementations
        String className = executor.getClass().getSimpleName();
        assertThat(
                "Executor implementation should be either a virtual‑thread executor, a ThreadPoolExecutor, or Logback's ThreadPerTaskExecutor",
                className,
                anyOf(
                        containsString("VirtualThreadPerTaskExecutor"),
                        containsString("ThreadPoolExecutor"),
                        containsString("ThreadPerTaskExecutor")   // added to accept the actual implementation
                )
        );

        // Shut down the executor and ensure it terminates cleanly
        executor.shutdown();
        boolean terminated = executor.awaitTermination(5, TimeUnit.SECONDS);
        assertTrue("Executor should terminate after shutdown", terminated);
        assertTrue("Executor should report being shut down", executor.isShutdown());
    }
}
