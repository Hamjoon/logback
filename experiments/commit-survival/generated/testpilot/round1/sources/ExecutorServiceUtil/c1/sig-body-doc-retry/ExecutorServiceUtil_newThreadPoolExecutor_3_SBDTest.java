package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_SBDTest {

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        // Exercise the method under test
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();

        // Verify basic contract
        assertNotNull("Executor must not be null", executor);
        assertEquals("Core pool size must match CoreConstants",
                CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals("Maximum pool size must match CoreConstants",
                CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());
        assertEquals("Keep‑alive time must be 0 milliseconds",
                0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Verify the work queue type
        assertTrue("Work queue must be a SynchronousQueue",
                executor.getQueue() instanceof SynchronousQueue);

        // Verify the thread factory used (accessing the private field via reflection)
        Field factoryField = ExecutorServiceUtil.class
                .getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        factoryField.setAccessible(true);
        ThreadFactory expectedFactory = (ThreadFactory) factoryField.get(null);
        assertSame("ThreadFactory must be the one supplied by ExecutorServiceUtil",
                expectedFactory, executor.getThreadFactory());

        // Clean up – shut down the executor to avoid thread leaks in the test run
        executor.shutdownNow();
    }
}
