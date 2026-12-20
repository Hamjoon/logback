package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive tests for {@link ExecutorServiceUtil}.
 */
public class ExecutorServiceUtilTest {

    /**
     * Verify that {@link ExecutorServiceUtil#newScheduledExecutorService()} creates a
     * {@link ScheduledThreadPoolExecutor} that uses the custom thread factory.
     * The factory must produce daemon threads whose names start with "logback-".
     */
    @Test
    public void testNewScheduledExecutorServiceThreadFactory() throws Exception {
        ScheduledExecutorService scheduled = ExecutorServiceUtil.newScheduledExecutorService();
        assertTrue(scheduled instanceof ScheduledThreadPoolExecutor);
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) scheduled;

        // Verify core pool size matches the constant
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize());

        // Submit a simple task and capture the thread that runs it
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Thread> threadRef = new AtomicReference<>();

        stpe.submit(() -> {
            threadRef.set(Thread.currentThread());
            latch.countDown();
        });

        assertTrue("Task did not complete in time", latch.await(2, TimeUnit.SECONDS));

        Thread worker = threadRef.get();
        assertNotNull("Worker thread should not be null", worker);
        assertTrue("Thread must be daemon", worker.isDaemon());
        assertThat(worker.getName(), startsWith("logback-"));

        // Clean up
        ExecutorServiceUtil.shutdown(scheduled);
        assertTrue(scheduled.isShutdown());
    }

    /**
     * Verify that {@link ExecutorServiceUtil#newThreadPoolExecutor()} creates a
     * {@link ThreadPoolExecutor} with the expected pool sizes and that its thread
     * factory produces correctly named daemon threads.
     */
    @Test
    public void testNewThreadPoolExecutorConfigurationAndFactory() {
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();

        // Validate pool size configuration
        assertEquals(CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());

        // Validate that the executor uses the custom thread factory
        ThreadFactory tf = executor.getThreadFactory();

        Thread t1 = tf.newThread(() -> {});
        Thread t2 = tf.newThread(() -> {});

        assertTrue(t1.isDaemon());
        assertTrue(t2.isDaemon());

        assertEquals("logback-1", t1.getName());
        assertEquals("logback-2", t2.getName());

        // Clean up
        ExecutorServiceUtil.shutdown(executor);
        assertTrue(executor.isShutdown());
    }

    /**
     * The deprecated {@code newExecutorService()} method should delegate to
     * {@code newThreadPoolExecutor()} and therefore return a {@link ThreadPoolExecutor}
     * with identical configuration.
     */
    @Test
    public void testDeprecatedNewExecutorService() {
        ExecutorService deprecated = ExecutorServiceUtil.newExecutorService();
        assertTrue(deprecated instanceof ThreadPoolExecutor);
        ThreadPoolExecutor executor = (ThreadPoolExecutor) deprecated;

        assertEquals(CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());

        // Verify thread factory behaviour (daemon + naming)
        ThreadFactory tf = executor.getThreadFactory();
        Thread t = tf.newThread(() -> {});
        assertTrue(t.isDaemon());
        assertEquals("logback-1", t.getName());

        ExecutorServiceUtil.shutdown(executor);
        assertTrue(executor.isShutdown());
    }

    /**
     * {@link ExecutorServiceUtil#shutdown(ExecutorService)} must be a no‑op for a
     * {@code null} argument and must invoke {@code shutdownNow()} for a non‑null
     * executor.
     */
    @Test
    public void testShutdownBehaviour() {
        // Null argument should not throw
        ExecutorServiceUtil.shutdown(null);

        // Non‑null executor should be shut down
        ExecutorService exec = Executors.newSingleThreadExecutor();
        assertFalse(exec.isShutdown());

        ExecutorServiceUtil.shutdown(exec);
        assertTrue(exec.isShutdown());
    }

    /**
     * {@link ExecutorServiceUtil#newAlternateThreadPoolExecutor()} should return a
     * virtual‑thread executor when the runtime supports it; otherwise it must fall
     * back to the regular {@link ThreadPoolExecutor}. In the typical test
     * environment (pre‑JDK 21) the fallback path is exercised.
     */
    @Test
    public void testNewAlternateThreadPoolExecutorFallback() {
        ExecutorService alt = ExecutorServiceUtil.newAlternateThreadPoolExecutor();

        // In the current test environment we expect a regular ThreadPoolExecutor
        assertTrue("Expected a ThreadPoolExecutor fallback", alt instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) alt;
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // Verify the custom thread factory behaviour on the fallback executor
        ThreadFactory tf = tpe.getThreadFactory();
        Thread t = tf.newThread(() -> {});
        assertTrue(t.isDaemon());
        assertEquals("logback-1", t.getName());

        ExecutorServiceUtil.shutdown(alt);
        assertTrue(alt.isShutdown());
    }

    /**
     * Ensure that the thread factory used by both scheduled and regular executors
     * increments its internal counter correctly across multiple thread creations.
     */
    @Test
    public void testThreadFactoryCounterIncrements() {
        ThreadPoolExecutor exec = ExecutorServiceUtil.newThreadPoolExecutor();
        ThreadFactory factory = exec.getThreadFactory();

        Thread a = factory.newThread(() -> {});
        Thread b = factory.newThread(() -> {});
        Thread c = factory.newThread(() -> {});

        assertEquals("logback-1", a.getName());
        assertEquals("logback-2", b.getName());
        assertEquals("logback-3", c.getName());

        ExecutorServiceUtil.shutdown(exec);
    }
}
