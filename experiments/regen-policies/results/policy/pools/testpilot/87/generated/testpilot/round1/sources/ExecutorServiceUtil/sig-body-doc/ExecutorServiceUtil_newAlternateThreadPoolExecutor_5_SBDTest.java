package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Tests for {@link ExecutorServiceUtil#newAlternateThreadPoolExecutor()}.
 */
public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SBDTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        // Obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull("Executor must not be null", executor);

        // Detect whether the current JDK supports virtual threads (Java 19+)
        boolean virtualThreadsSupported;
        try {
            Class.forName("java.lang.VirtualThread");
            virtualThreadsSupported = true;
        } catch (ClassNotFoundException e) {
            virtualThreadsSupported = false;
        }

        if (virtualThreadsSupported) {
            // On JDKs with virtual threads the implementation should return a
            // ThreadPerTaskExecutor (or at least not a ThreadPoolExecutor).
            String execClassName = executor.getClass().getName();
            assertTrue(
                "Expected a virtual‑thread executor, but got " + execClassName,
                execClassName.contains("ThreadPerTaskExecutor") ||
                !(executor instanceof ThreadPoolExecutor)
            );
        } else {
            // On older JDKs the fallback is a regular ThreadPoolExecutor.
            assertTrue(
                "Expected a ThreadPoolExecutor on JDKs without virtual threads",
                executor instanceof ThreadPoolExecutor
            );
        }

        // Clean up – shut down the executor to avoid thread leaks.
        executor.shutdownNow();
        // Give it a moment to terminate; if it doesn't, the test will still pass
        // because we are only interested in the type of the returned executor.
    }
}
