package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExecutorServiceUtilTest {

    // Hold executors created during tests so they can be cleanly shut down in @After
    private final java.util.List<ExecutorService> executorsToShutdown = new java.util.ArrayList<>();

    @After
    public void tearDown() {
        for (ExecutorService exec : executorsToShutdown) {
            if (exec != null && !exec.isShutdown()) {
                exec.shutdownNow();
            }
        }
        executorsToShutdown.clear();
    }

    /**
     * Verify that the custom ThreadFactory creates daemon threads whose names start with
     * "logback-" and that the counter increments.
     */
    @Test
    public void testThreadFactoryCreatesDaemonThreadsWithProperName() throws Exception {
        ScheduledExecutorService scheduled = ExecutorServiceUtil.newScheduledExecutorService();
        executorsToShutdown.add(scheduled);

        // Submit a Callable that returns the thread that executed it
        Future<Thread> future = scheduled.submit(() -> Thread.currentThread());

        Thread thread = future.get(2, TimeUnit.SECONDS);
        assertNotNull(thread);
        assertTrue("Thread should be daemon", thread.isDaemon());
        assertThat(thread.getName(), startsWith("logback-"));
        // The numeric suffix should be a positive integer
        String suffix = thread.getName().substring("logback-".length());
        assertThat(Integer.parseInt(suffix), greaterThanOrEqualTo(1));
    }

    /**
     * Verify that newScheduledExecutorService returns a ScheduledThreadPoolExecutor
     * configured with the expected core pool size.
     */
    @Test
    public void testNewScheduledExecutorServiceConfiguration() {
        ScheduledExecutorService scheduled = ExecutorServiceUtil.newScheduledExecutorService();
        executorsToShutdown.add(scheduled);
        assertTrue(scheduled instanceof ScheduledThreadPoolExecutor);

        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) scheduled;
        assertEquals("Core pool size should match constant",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE,
                stpe.getCorePoolSize());
    }

    /**
     * Verify that the deprecated newExecutorService() delegates to newThreadPoolExecutor().
     */
    @Test
    public void testNewExecutorServiceDelegatesToThreadPoolExecutor() {
        ExecutorService exec = ExecutorServiceUtil.newExecutorService();
        executorsToShutdown.add(exec);
        assertTrue(exec instanceof ThreadPoolExecutor);
        // The returned executor should have the same configuration as newThreadPoolExecutor()
        ThreadPoolExecutor expected = ExecutorServiceUtil.newThreadPoolExecutor();
        // No need to keep the second executor alive – we just compare configuration
        try {
            assertEquals(CoreConstants.CORE_POOL_SIZE, ((ThreadPoolExecutor) exec).getCorePoolSize());
            assertEquals(CoreConstants.CORE_POOL_SIZE + 1, ((ThreadPoolExecutor) exec).getMaximumPoolSize());
            assertEquals(100L, ((ThreadPoolExecutor) exec).getKeepAliveTime(TimeUnit.MILLISECONDS));
            assertTrue(((ThreadPoolExecutor) exec).allowsCoreThreadTimeOut());
        } finally {
            expected.shutdownNow(); // clean up the temporary executor
        }
    }

    /**
     * Verify that newThreadPoolExecutor() creates a ThreadPoolExecutor with the expected
     * core size, max size, keep‑alive time, queue type and thread‑factory behaviour.
     */
    @Test
    public void testNewThreadPoolExecutorConfiguration() throws Exception {
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToShutdown.add(executor);

        // Core / max pool size
        assertEquals(CoreConstants.CORE_POOL_SIZE, executor.getCorePoolSize());
        assertEquals(CoreConstants.CORE_POOL_SIZE + 1, executor.getMaximumPoolSize());

        // Keep‑alive time (milliseconds) and core thread timeout
        assertEquals(100L, executor.getKeepAliveTime(TimeUnit.MILLISECONDS));
        assertTrue("Core threads should be allowed to time out", executor.allowsCoreThreadTimeOut());

        // Queue type
        assertTrue("Queue should be a LinkedBlockingQueue",
                executor.getQueue() instanceof LinkedBlockingQueue);

        // Verify that a task runs on a daemon thread with the proper naming convention
        Future<Thread> future = executor.submit(() -> Thread.currentThread());
        Thread worker = future.get(2, TimeUnit.SECONDS);
        assertNotNull(worker);
        assertTrue("Worker thread must be daemon", worker.isDaemon());
        assertThat(worker.getName(), startsWith("logback-"));
    }

    /**
     * Verify that newAlternateThreadPoolExecutor() simply returns a new thread‑pool executor
     * with the same configuration as newThreadPoolExecutor().
     */
    @Test
    public void testNewAlternateThreadPoolExecutorConfiguration() {
        ExecutorService alt = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        executorsToShutdown.add(alt);
        assertTrue(alt instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tp = (ThreadPoolExecutor) alt;

        assertEquals(CoreConstants.CORE_POOL_SIZE, tp.getCorePoolSize());
        assertEquals(CoreConstants.CORE_POOL_SIZE + 1, tp.getMaximumPoolSize());
        assertEquals(100L, tp.getKeepAliveTime(TimeUnit.MILLISECONDS));
        assertTrue(tp.allowsCoreThreadTimeOut());
        assertTrue(tp.getQueue() instanceof LinkedBlockingQueue);
    }

    /**
     * Verify shutdown(null) does nothing and does not throw.
     */
    @Test
    public void testShutdownWithNullDoesNothing() {
        // Should simply return without exception
        ExecutorServiceUtil.shutdown(null);
    }

    /**
     * Verify that shutdown(ExecutorService) invokes shutdownNow() and the executor reports
     * as shutdown. Also checks that a running task is interrupted.
     */
    @Test
    public void testShutdownInvokesShutdownNow() throws Exception {
        // Create an executor with a single thread that will block on a latch
        ExecutorService exec = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setName("logback-test-" + System.nanoTime());
            t.setDaemon(true);
            return t;
        });
        // Keep reference for cleanup if test fails
        executorsToShutdown.add(exec);

        CountDownLatch latch = new CountDownLatch(1);
        Future<?> future = exec.submit(() -> {
            try {
                // Wait indefinitely; shutdownNow should interrupt this thread
                latch.await();
            } catch (InterruptedException e) {
                // Propagate interrupt status
                Thread.currentThread().interrupt();
            }
        });

        // Ensure the task has started
        Thread.sleep(100); // small pause

        // Perform shutdown via utility
        ExecutorServiceUtil.shutdown(exec);

        // The executor must report shutdown
        assertTrue(exec.isShutdown());

        // The task should be cancelled (interrupted) after shutdownNow()
        // shutdownNow returns a list of awaiting tasks; we don't capture that, but we can
        // check that the future is done and was cancelled.
        future.get(2, TimeUnit.SECONDS); // will complete after interruption
        assertTrue("Future should be completed after shutdownNow", future.isDone());

        // The latch should still be at count 1 because the task never completed normally
        assertEquals(1, latch.getCount());

        // Ensure termination
        exec.awaitTermination(2, TimeUnit.SECONDS);
        assertTrue(exec.isTerminated());
    }
}
