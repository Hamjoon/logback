package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ExecutorServiceUtil_newExecutorService_2_SDTest {

    @Test
    public void testNewExecutorService() throws Exception {
        // obtain the executor
        ExecutorService executor = ExecutorServiceUtil.newExecutorService();

        // basic sanity checks
        assertNotNull("ExecutorService should not be null", executor);
        assertTrue("ExecutorService should be a ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) executor;

        // Logback's default core pool size is 0
        assertEquals("Core pool size should be 0", 0, tpe.getCorePoolSize());

        // Verify the maximum pool size matches Logback's default
        int expectedMaxThreads = CoreConstants.DEFAULT_MAX_THREADS;
        assertEquals("Maximum pool size should match CoreConstants.DEFAULT_MAX_THREADS",
                expectedMaxThreads, tpe.getMaximumPoolSize());

        // Verify keep‑alive time (in milliseconds) matches Logback's default
        long expectedKeepAlive = CoreConstants.DEFAULT_KEEPALIVE_TIME_MILLIS;
        assertEquals("Keep‑alive time should match CoreConstants.DEFAULT_KEEPALIVE_TIME_MILLIS",
                expectedKeepAlive, tpe.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Verify the work queue is a bounded LinkedBlockingQueue with the expected capacity
        assertTrue("Work queue should be a LinkedBlockingQueue",
                tpe.getQueue() instanceof LinkedBlockingQueue);
        LinkedBlockingQueue<?> queue = (LinkedBlockingQueue<?>) tpe.getQueue();

        // The capacity field of LinkedBlockingQueue is private; use reflection to read it
        Field capacityField = LinkedBlockingQueue.class.getDeclaredField("capacity");
        capacityField.setAccessible(true);
        int actualCapacity = (int) capacityField.get(queue);
        int expectedCapacity = CoreConstants.DEFAULT_MAX_QUEUE_SIZE;
        assertEquals("Queue capacity should match CoreConstants.DEFAULT_MAX_QUEUE_SIZE",
                expectedCapacity, actualCapacity);

        // Clean up the executor
        executor.shutdownNow();
    }
}
