package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.SynchronousQueue;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExecutorServiceUtil_newThreadPoolExecutor_3_STest {

    @Test
    public void testNewThreadPoolExecutor() {
        // obtain the executor
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();

        // basic configuration checks
        assertEquals("core pool size should be 0", 0, executor.getCorePoolSize());
        assertEquals("maximum pool size should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, executor.getMaximumPoolSize());

        // keep‑alive time should be 60 seconds in milliseconds
        long expectedKeepAlive = TimeUnit.SECONDS.toMillis(60L);
        assertEquals("keep‑alive time should be 60 seconds in milliseconds",
                expectedKeepAlive, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // queue type
        assertTrue("queue should be a SynchronousQueue",
                executor.getQueue() instanceof SynchronousQueue);

        // thread‑factory checks
        ThreadFactory tf = executor.getThreadFactory();
        Thread testThread = tf.newThread(() -> {});
        assertTrue("threads created by the factory must be daemon threads", testThread.isDaemon());
        assertThat("thread name should start with the logback prefix",
                testThread.getName(), startsWith("logback-"));

        // sanity execution test – submit a trivial task and ensure it runs
        final boolean[] ran = {false};
        executor.submit(() -> ran[0] = true);
        executor.shutdown();
        try {
            // wait a short time for the task to complete
            boolean terminated = executor.awaitTermination(2, TimeUnit.SECONDS);
            assertTrue("executor should terminate after shutdown", terminated);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("awaitTermination was interrupted");
        }
        assertTrue("submitted task should have been executed", ran[0]);
    }
}
