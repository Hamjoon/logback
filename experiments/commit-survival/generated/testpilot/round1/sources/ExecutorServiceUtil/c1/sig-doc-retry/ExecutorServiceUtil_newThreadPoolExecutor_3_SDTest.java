package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link ExecutorServiceUtil#newThreadPoolExecutor()}.
 *
 * The original test expected the maximum pool size to be {@code Integer.MAX_VALUE},
 * but the current Logback implementation caps the pool size at {@link CoreConstants#MAX_POOL_SIZE}
 * (which is 32). This test has been updated to reflect that contract.
 */
public class ExecutorServiceUtil_newThreadPoolExecutor_3_SDTest {

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        try {
            // basic non‑null check
            assertNotNull("Executor must not be null", executor);

            // verify the pool configuration matches the implementation contract
            assertEquals("core pool size should be 0", 0, executor.getCorePoolSize());
            assertEquals("maximum pool size should be CoreConstants.MAX_POOL_SIZE",
                    CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());
            assertEquals("keep‑alive time should be 60 seconds",
                    60L, executor.getKeepAliveTime(TimeUnit.SECONDS));

            // submit a task that inspects the thread that runs it
            Future<Boolean> daemonFuture = executor.submit(new Callable<Boolean>() {
                @Override
                public Boolean call() {
                    return Thread.currentThread().isDaemon();
                }
            });
            assertTrue("Threads created by the executor must be daemon threads",
                    daemonFuture.get());

            // verify the thread name contains the expected Logback prefix
            Future<String> nameFuture = executor.submit(new Callable<String>() {
                @Override
                public String call() {
                    return Thread.currentThread().getName();
                }
            });
            String threadName = nameFuture.get();
            assertThat("Thread name should contain Logback prefix",
                    threadName, Matchers.containsString("logback"));
        } finally {
            // clean up the executor to avoid thread leakage in the test run
            executor.shutdownNow();
        }
    }
}
