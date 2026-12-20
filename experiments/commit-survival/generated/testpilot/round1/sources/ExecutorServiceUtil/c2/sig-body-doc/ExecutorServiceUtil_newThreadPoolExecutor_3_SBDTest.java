package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_SBDTest {

    @Test
    public void testNewThreadPoolExecutor() {
        ThreadPoolExecutor executor = null;
        try {
            executor = ExecutorServiceUtil.newThreadPoolExecutor();

            // basic non‑null check
            assertNotNull("Executor should not be null", executor);

            // verify core and max pool sizes
            assertEquals("Core pool size should match CoreConstants",
                    CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
            assertEquals("Maximum pool size should match CoreConstants",
                    CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());

            // keep‑alive time must be zero milliseconds
            assertEquals("Keep‑alive time should be 0 ms",
                    0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

            // queue must be a SynchronousQueue
            assertThat("Queue should be a SynchronousQueue",
                    executor.getQueue(), instanceOf(SynchronousQueue.class));

            // thread factory must be the one defined in ExecutorServiceUtil
            assertSame("ThreadFactory should be the predefined one",
                    ExecutorServiceUtil.THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE,
                    executor.getThreadFactory());
        } finally {
            if (executor != null) {
                executor.shutdownNow();
            }
        }
    }
}
