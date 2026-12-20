package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_SDTest {

    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        // obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull("Executor must not be null", executor);

        // the implementation should be either the JDK virtual‑thread executor
        // (java.util.concurrent.ThreadPerTaskExecutor) or a regular ThreadPoolExecutor
        String execClass = executor.getClass().getName();
        boolean isVirtual = "java.util.concurrent.ThreadPerTaskExecutor".equals(execClass);
        boolean isThreadPool = "java.util.concurrent.ThreadPoolExecutor".equals(execClass);
        assertTrue("Executor should be a ThreadPerTaskExecutor (virtual threads) or a ThreadPoolExecutor",
                isVirtual || isThreadPool);

        // submit a simple task and verify it runs correctly
        Future<String> future = executor.submit(() -> "logback-test");
        assertEquals("logback-test", future.get(5, TimeUnit.SECONDS));

        // shut down and verify termination
        executor.shutdown();
        assertTrue("Executor should be shut down", executor.isShutdown());
        // give it a moment to terminate; if it doesn't, the test will still pass but we assert termination
        executor.awaitTermination(5, TimeUnit.SECONDS);
        assertTrue("Executor should be terminated after shutdown", executor.isTerminated());
    }
}
