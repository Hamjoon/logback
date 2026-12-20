package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_SBDTest {

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        // Obtain the executor
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();

        try {
            // Verify core pool size
            assertEquals("Core pool size should match CoreConstants.CORE_POOL_SIZE",
                    CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());

            // Verify maximum pool size
            assertEquals("Maximum pool size should be CORE_POOL_SIZE + 1",
                    CoreConstants.CORE_POOL_SIZE + 1, executor.getMaximumPoolSize());

            // Verify keep‑alive time (in milliseconds)
            assertEquals("Keep‑alive time should be 100 ms",
                    100L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

            // Verify that core threads are allowed to time out
            assertTrue("Core threads should be allowed to time out", executor.allowsCoreThreadTimeOut());

            // Verify the work queue type
            assertTrue("Work queue should be a LinkedBlockingQueue",
                    executor.getQueue() instanceof LinkedBlockingQueue);

            // Verify the thread factory used via reflection (the field is private)
            Field tfField = ExecutorServiceUtil.class.getDeclaredField(
                    "THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
            tfField.setAccessible(true);
            ThreadFactory expectedFactory = (ThreadFactory) tfField.get(null);
            assertSame("Thread factory should be the one defined in ExecutorServiceUtil",
                    expectedFactory, executor.getThreadFactory());
        } finally {
            // Clean up to avoid leaking threads after the test
            executor.shutdownNow();
        }
    }
}
