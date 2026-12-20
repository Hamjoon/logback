package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SBDTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        // Obtain the executor from the utility method
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();

        // Basic sanity checks
        assertNotNull("Executor should not be null", executor);
        assertTrue("Executor should implement ExecutorService", executor instanceof ExecutorService);

        // The implementation may be a ThreadPoolExecutor (pre‑JDK‑21) or the
        // JDK‑21+ virtual‑thread‑per‑task executor. Accept either.
        boolean isThreadPoolExecutor = executor instanceof ThreadPoolExecutor;
        boolean isVirtualThreadExecutor = executor.getClass().getName()
                .contains("VirtualThreadPerTaskExecutor");

        assertTrue(
                "Executor should be a ThreadPoolExecutor (fallback) or a VirtualThreadPerTaskExecutor (JDK 21+)",
                isThreadPoolExecutor || isVirtualThreadExecutor
        );

        // Submit a simple task and verify it executes correctly
        Callable<String> task = () -> "logback-test";
        Future<String> future = executor.submit(task);
        String result = future.get(); // will block until completion
        assertEquals("Task should return the expected string", "logback-test", result);

        // Clean up
        executor.shutdownNow();
    }
}
