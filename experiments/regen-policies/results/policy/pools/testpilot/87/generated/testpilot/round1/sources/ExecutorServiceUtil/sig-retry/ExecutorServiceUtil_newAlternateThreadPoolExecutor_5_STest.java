package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExecutorServiceUtil_newAlternateThreadPoolExecutor_5_STest {

    @Test
    public void testNewAlternateThreadPoolExecutor() {
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        try {
            // basic non‑null check
            assertNotNull("Executor must not be null", executor);
            // must be a ThreadPoolExecutor
            assertTrue("Executor should be a ThreadPoolExecutor",
                    executor instanceof ThreadPoolExecutor);
            ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

            // configuration checks
            assertEquals("Core pool size must be 0", 0, tpe.getCorePoolSize());
            // The constant ALTERNATE_POOL_MAX_THREADS is not available in the current CoreConstants,
            // but the expected value is defined by Logback as 200.
            assertEquals("Maximum pool size must match the expected default (200)",
                    200, tpe.getMaximumPoolSize());
            assertEquals("Keep‑alive time must be 60 seconds",
                    60L, tpe.getKeepAliveTime(TimeUnit.SECONDS));
            assertTrue("Work queue must be a SynchronousQueue",
                    tpe.getQueue() instanceof SynchronousQueue);

            // thread‑factory checks
            ThreadFactory tf = tpe.getThreadFactory();
            Thread sampleThread = tf.newThread(() -> {});
            assertTrue("Threads created by the factory must be daemon",
                    sampleThread.isDaemon());
            assertThat("Thread name must start with the expected prefix",
                    sampleThread.getName(), startsWith("logback-alternate-"));
        } finally {
            // ensure the executor is shut down so the test JVM can exit cleanly
            executor.shutdownNow();
        }
    }
}
