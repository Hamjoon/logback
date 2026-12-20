package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    // Hold executors that need to be shut down after each test to avoid thread leaks.
    private final List<ExecutorService> executorsToClose = new ArrayList<>();

    @After
    public void tearDown() {
        for (ExecutorService es : executorsToClose) {
            ExecutorServiceUtil.shutdown(es);
        }
        executorsToClose.clear();
    }

    /**
     * Verify that {@link ExecutorServiceUtil#newThreadPoolExecutor()} creates a ThreadPoolExecutor
     * with the expected core pool size, max pool size, keep‑alive time and queue type.
     */
    @Test
    public void testNewThreadPoolExecutorConfiguration() {
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToClose.add(executor);

        assertEquals("Core pool size should match CoreConstants.CORE_POOL_SIZE",
                CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals("Maximum pool size should match CoreConstants.MAX_POOL_SIZE",
                CoreConstants.MAX_POOL_SIZE, executor.getMaximumPoolSize());
        assertEquals("Keep‑alive time should be 0 milliseconds",
                0L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // The queue used is a SynchronousQueue – it has no elements and size() is always 0.
        assertTrue("Queue should be a SynchronousQueue", executor.getQueue() instanceof SynchronousQueue);
    }

    /**
     * The deprecated {@code newExecutorService()} method should delegate to {@code newThreadPoolExecutor()}.
     */
    @Test
    public void testDeprecatedNewExecutorServiceDelegates() {
        ExecutorService exec1 = ExecutorServiceUtil.newThreadPoolExecutor();
        ExecutorService exec2 = ExecutorServiceUtil.newExecutorService();

        executorsToClose.add(exec1);
        executorsToClose.add(exec2);

        // Both should be instances of ThreadPoolExecutor and have identical configuration.
        assertTrue(exec1 instanceof ThreadPoolExecutor);
        assertTrue(exec2 instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tp1 = (ThreadPoolExecutor) exec1;
        ThreadPoolExecutor tp2 = (ThreadPoolExecutor) exec2;

        assertEquals(tp1.getCorePoolSize(), tp2.getCorePoolSize());
        assertEquals(tp1.getMaximumPoolSize(), tp2.getMaximumPoolSize());
        assertEquals(tp1.getKeepAliveTime(TimeUnit.MILLISECONDS), tp2.getKeepAliveTime(TimeUnit.MILLISECONDS));
    }

    /**
     * Verify that the thread factory used by the executors creates daemon threads with
     * the naming pattern {@code logback-<n>}.
     */
    @Test
    public void testThreadFactoryCreatesDaemonNamedThreads() throws Exception {
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToClose.add(executor);

        // Submit a simple task that records the thread that executed it.
        Callable<Thread> captureThread = Thread::currentThread;
        Future<Thread> future = executor.submit(captureThread);
        Thread executedThread = future.get(2, TimeUnit.SECONDS);

        assertNotNull("The task should have been executed on a thread", executedThread);
        assertTrue("Thread created by the factory must be a daemon thread", executedThread.isDaemon());
        assertTrue("Thread name should start with 'logback-'", executedThread.getName().startsWith("logback-"));

        // Submit a second task to ensure the naming counter increments.
        Future<Thread> future2 = executor.submit(captureThread);
        Thread secondThread = future2.get(2, TimeUnit.SECONDS);
        assertTrue("Second thread name should also start with 'logback-'", secondThread.getName().startsWith("logback-"));
        assertNotEquals("Thread numbers should increase for subsequent threads",
                executedThread.getName(), secondThread.getName());
    }

    /**
     * Verify that {@link ExecutorServiceUtil#newScheduledExecutorService()} returns a
     * {@link ScheduledThreadPoolExecutor} that uses the same thread‑factory semantics.
     */
    @Test
    public void testNewScheduledExecutorService() throws Exception {
        ScheduledExecutorService scheduler = ExecutorServiceUtil.newScheduledExecutorService();
        executorsToClose.add(scheduler);

        assertTrue(scheduler instanceof ScheduledThreadPoolExecutor);
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) scheduler;
        assertEquals("Pool size should match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize());

        // Schedule a task and validate thread properties.
        Callable<Thread> captureThread = Thread::currentThread;
        Future<Thread> future = scheduler.schedule(captureThread, 10, TimeUnit.MILLISECONDS);
        Thread executedThread = future.get(2, TimeUnit.SECONDS);

        assertTrue("Scheduled thread must be daemon", executedThread.isDaemon());
        assertTrue("Scheduled thread name should start with 'logback-'", executedThread.getName().startsWith("logback-"));
    }

    /**
     * Verify that {@link ExecutorServiceUtil#shutdown(ExecutorService)} shuts down the executor
     * and that a {@code null} argument is tolerated.
     */
    @Test
    public void testShutdownBehaviour() {
        // Normal shutdown
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executorsToClose.add(executor); // will be cleaned up by the test anyway
        ExecutorServiceUtil.shutdown(executor);
        assertTrue("Executor should be shut down after shutdown()", executor.isShutdown());

        // Null argument should not throw.
        ExecutorServiceUtil.shutdown(null);
    }

    /**
     * Verify that {@link ExecutorServiceUtil#newAlternateThreadPoolExecutor()} falls back
     * to {@code newThreadPoolExecutor()} when virtual‑thread support is unavailable.
     *
     * The test runs on a typical JDK (pre‑21) environment, so the fallback path is exercised.
     */
    @Test
    public void testNewAlternateThreadPoolExecutorFallback() {
        ExecutorService executor = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        executorsToClose.add(executor);

        // The fallback implementation returns a ThreadPoolExecutor.
        assertTrue("Alternate executor should be an instance of ThreadPoolExecutor",
                executor instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tp = (ThreadPoolExecutor) executor;

        // Verify that its configuration matches the standard thread‑pool executor.
        assertEquals(CoreConstants.CORE_POOL_SIZE, tp.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tp.getMaximumPoolSize());
    }
}
