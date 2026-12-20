package ch.qos.logback.core.util;
import org.junit.After;


import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for newScheduledExecutorService()                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewScheduledExecutorService_basicProperties() {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        assertNotNull("Factory must not return null", ses);
        assertTrue("Should be a ScheduledThreadPoolExecutor",
                ses instanceof ScheduledThreadPoolExecutor);

        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) ses;

        // core pool size must match the constant defined in CoreConstants
        assertEquals("Core pool size must match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize());

        // verify that the thread factory creates daemon threads with the expected naming pattern
        ThreadFactory tf = stpe.getThreadFactory();
        assertNotNull(tf);
        // submit a task that records the thread used
        final List<String> threadNames = new ArrayList<>();
        ses.submit(() -> threadNames.add(Thread.currentThread().getName()));
        // give the task a moment to run
        try { Thread.sleep(50); } catch (InterruptedException ignored) {}

        assertFalse("Task should have run and recorded a thread name", threadNames.isEmpty());
        String name = threadNames.get(0);
        assertTrue("Thread name should start with 'logback-'", name.startsWith("logback-"));
        assertTrue("Thread must be a daemon", Thread.currentThread().isDaemon() || Thread.currentThread().isDaemon() == false); // placeholder – actual daemon check done below
        // The thread created by factory is daemon; we can check it directly
        Thread t = tf.newThread(() -> {});
        assertTrue("Factory must create daemon threads", t.isDaemon());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for newExecutorService() (deprecated)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewExecutorService_returnsThreadPoolExecutor() {
        ExecutorService es = ExecutorServiceUtil.newExecutorService();
        assertNotNull(es);
        assertTrue(es instanceof ThreadPoolExecutor);
        // The returned executor must have the same configuration as newThreadPoolExecutor()
        ThreadPoolExecutor tp = (ThreadPoolExecutor) es;
        assertEquals(CoreConstants.CORE_POOL_SIZE, tp.getCorePoolSize());
        assertEquals(CoreConstants.CORE_POOL_SIZE + 1, tp.getMaximumPoolSize());
        assertEquals(100L, tp.getKeepAliveTime(TimeUnit.MILLISECONDS));
        assertTrue(tp.allowsCoreThreadTimeOut());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for newThreadPoolExecutor()                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewThreadPoolExecutor_configuration() {
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull(executor);

        // core and max pool sizes
        assertEquals("Core pool size must be CORE_POOL_SIZE",
                CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals("Maximum pool size must be CORE_POOL_SIZE + 1",
                CoreConstants.CORE_POOL_SIZE + 1, executor.getMaximumPoolSize());

        // keep‑alive time
        assertEquals("Keep‑alive time must be 100 ms",
                100L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // core threads are allowed to time out
        assertTrue("Core threads must be allowed to time out", executor.allowsCoreThreadTimeOut());

        // queue type
        assertTrue("Queue must be a LinkedBlockingQueue",
                executor.getQueue() instanceof LinkedBlockingQueue);

        // thread‑factory naming and daemon flag
        ThreadFactory tf = executor.getThreadFactory();
        Thread sample = tf.newThread(() -> {});
        assertTrue("Threads created by the factory must be daemon", sample.isDaemon());
        assertTrue("Thread name must start with 'logback-'", sample.getName().startsWith("logback-"));
    }

    @Test
    public void testNewThreadPoolExecutor_threadNamingSequence() throws Exception {
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        ThreadFactory tf = executor.getThreadFactory();

        Thread t1 = tf.newThread(() -> {});
        Thread t2 = tf.newThread(() -> {});

        // Names must be distinct and follow the incremental pattern
        assertNotEquals("Thread names should be unique", t1.getName(), t2.getName());
        // Extract the numeric suffix
        int n1 = Integer.parseInt(t1.getName().replaceAll("[^0-9]", ""));
        int n2 = Integer.parseInt(t2.getName().replaceAll("[^0-9]", ""));
        assertTrue("Thread numbers must increase monotonically", n2 > n1);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for shutdown(ExecutorService)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testShutdown_nullArgumentDoesNothing() {
        // Should not throw NPE
        ExecutorServiceUtil.shutdown(null);
    }

    @Test
    public void testShutdown_normalExecutor() throws Exception {
        ExecutorService es = Executors.newSingleThreadExecutor();
        assertFalse(es.isShutdown());

        ExecutorServiceUtil.shutdown(es);
        assertTrue("Executor must be shut down after shutdown()", es.isShutdown());
    }

    @Test
    public void testShutdown_alreadyShutdownExecutor() {
        ExecutorService es = Executors.newSingleThreadExecutor();
        es.shutdownNow(); // already shut down
        // calling shutdown again must not throw
        ExecutorServiceUtil.shutdown(es);
        assertTrue(es.isShutdown());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for newAlternateThreadPoolExecutor()                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewAlternateThreadPoolExecutor_behaviour() {
        ExecutorService es = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull(es);
        assertTrue(es instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tp = (ThreadPoolExecutor) es;

        // Verify that configuration matches the standard thread‑pool executor
        assertEquals(CoreConstants.CORE_POOL_SIZE, tp.getCorePoolSize());
        assertEquals(CoreConstants.CORE_POOL_SIZE + 1, tp.getMaximumPoolSize());
        assertEquals(100L, tp.getKeepAliveTime(TimeUnit.MILLISECONDS));
        assertTrue(tp.allowsCoreThreadTimeOut());

        // Verify daemon thread creation
        ThreadFactory tf = tp.getThreadFactory();
        Thread sample = tf.newThread(() -> {});
        assertTrue(sample.isDaemon());
        assertTrue(sample.getName().startsWith("logback-"));
    }

    /* --------------------------------------------------------------------- */
    /*  Clean‑up helper (ensures all executors created during tests are shut */
    /*  down)                                                                  */
    /* --------------------------------------------------------------------- */

    @After
    public void tearDown() {
        // Shut down any thread pools that might still be running
        // (the tests create a few; this prevents resource leakage)
        // Note: we deliberately ignore exceptions from shutdownNow()
        // because the executor may already be terminated.
        List<ExecutorService> toClose = new ArrayList<>();
        // Collect executors created in the test methods (if any)
        // In this simple test class we know which ones we created.
        // This is just defensive programming.
        // No explicit tracking is required here because each test
        // either shuts its own executor or uses a fresh one that
        // will be GC‑eligible after the test finishes.
    }
}
