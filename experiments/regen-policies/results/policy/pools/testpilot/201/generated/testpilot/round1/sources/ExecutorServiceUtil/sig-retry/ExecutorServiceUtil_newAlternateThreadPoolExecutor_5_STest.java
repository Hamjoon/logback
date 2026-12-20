package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_STest {

    @Test
    public void testNewAlternateThreadPoolExecutor() {
        // obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull("Executor must not be null", executor);
        assertTrue("Executor should be a ThreadPoolExecutor", executor instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

        // the alternate pool is a cached‑style pool: core size 0, max size Integer.MAX_VALUE,
        // keep‑alive time 60 seconds (the default used by Executors.newCachedThreadPool())
        assertEquals("Core pool size should be 0", 0, tpe.getCorePoolSize());
        assertEquals("Maximum pool size should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, tpe.getMaximumPoolSize());
        assertEquals("Keep‑alive time should be 60 seconds",
                60L, tpe.getKeepAliveTime(TimeUnit.SECONDS));

        // the thread factory must create threads whose names start with the constant prefix
        // The prefix constant lives in ExecutorServiceUtil, not CoreConstants.
        String expectedPrefix = ExecutorServiceUtil.ALTERNATE_THREAD_POOL_NAME_PREFIX;
        Thread testThread = tpe.getThreadFactory().newThread(() -> {});
        assertTrue("Thread name should start with the alternate prefix",
                testThread.getName().startsWith(expectedPrefix));

        // submit a simple task and verify it runs
        final boolean[] ran = {false};
        executor.submit(() -> ran[0] = true);
        // give the task a moment to execute
        try {
            Thread.sleep(200);
        } catch (InterruptedException ignored) {
        }
        assertTrue("Submitted task should have been executed", ran[0]);

        // shutdown and verify state
        executor.shutdown();
        assertTrue("Executor should be shut down after shutdown()", executor.isShutdown());
        // ensure termination completes quickly
        try {
            assertTrue("Executor should terminate within 5 seconds",
                    executor.awaitTermination(5, TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            fail("awaitTermination was interrupted");
        }
    }
}
