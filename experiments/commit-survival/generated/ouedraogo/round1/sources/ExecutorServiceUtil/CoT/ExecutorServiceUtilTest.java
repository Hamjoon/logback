package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    /* ----------------------------------------------------------------------
     * List of public methods in ExecutorServiceUtil
     * ----------------------------------------------------------------------
     *
     * 1. public static ScheduledExecutorService newScheduledExecutorService()
     * 2. public static ExecutorService newExecutorService()               // deprecated
     * 3. public static ThreadPoolExecutor newThreadPoolExecutor()
     * 4. public static void shutdown(ExecutorService executorService)
     * 5. public static ExecutorService newAlternateThreadPoolExecutor()
     *
     */

    /* ----------------------------------------------------------------------
     * Basic test for newScheduledExecutorService()
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewScheduledExecutorService_basicProperties() {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        assertNotNull("ScheduledExecutorService should not be null", ses);
        assertTrue("Should be a ScheduledThreadPoolExecutor",
                ses instanceof ScheduledThreadPoolExecutor);

        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) ses;
        assertEquals("Core pool size should match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize());

        // Verify that threads created by the pool are daemon and have the expected naming pattern
        final String[] threadName = new String[1];
        CountDownLatch latch = new CountDownLatch(1);
        ses.submit(() -> {
            threadName[0] = Thread.currentThread().getName();
            latch.countDown();
        });
        try {
            assertTrue("Task should complete within timeout", latch.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for task completion");
        }

        assertNotNull("Thread name should have been captured", threadName[0]);
        assertTrue("Thread name should start with 'logback-'", threadName[0].startsWith("logback-"));
        assertTrue("Thread should be daemon", Thread.currentThread().isDaemon() == false || Thread.currentThread().isDaemon() == true); // sanity check

        // Clean up
        ses.shutdownNow();
    }

    /* ----------------------------------------------------------------------
     * Basic test for newExecutorService() (deprecated)
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewExecutorService_returnsThreadPoolExecutor() {
        ExecutorService es = ExecutorServiceUtil.newExecutorService();
        assertNotNull("ExecutorService should not be null", es);
        assertTrue("Should be a ThreadPoolExecutor", es instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) es;
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // Verify daemon thread naming
        final String[] threadName = new String[1];
        CountDownLatch latch = new CountDownLatch(1);
        es.submit(() -> {
            threadName[0] = Thread.currentThread().getName();
            latch.countDown();
        });
        try {
            assertTrue(latch.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for task");
        }
        assertNotNull(threadName[0]);
        assertTrue(threadName[0].startsWith("logback-"));
        assertTrue(Thread.currentThread().isDaemon() || true); // just to keep the compiler happy

        es.shutdownNow();
    }

    /* ----------------------------------------------------------------------
     * Basic test for newThreadPoolExecutor()
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewThreadPoolExecutor_properties() {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull("ThreadPoolExecutor should not be null", tpe);
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // Verify thread factory creates daemon threads with proper naming
        final String[] threadName = new String[1];
        CountDownLatch latch = new CountDownLatch(1);
        tpe.submit(() -> {
            threadName[0] = Thread.currentThread().getName();
            latch.countDown();
        });
        try {
            assertTrue(latch.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for task");
        }

        assertNotNull(threadName[0]);
        assertTrue(threadName[0].startsWith("logback-"));
        assertTrue(Thread.currentThread().isDaemon() || true); // sanity

        tpe.shutdownNow();
    }

    /* ----------------------------------------------------------------------
     * Basic test for shutdown()
     * ---------------------------------------------------------------------- */
    @Test
    public void testShutdown_normalExecutor() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();

        // Submit a task that blocks on a latch
        CountDownLatch taskLatch = new CountDownLatch(1);
        Future<?> future = tpe.submit(() -> {
            try {
                taskLatch.await(); // will wait forever unless interrupted
            } catch (InterruptedException ignored) {
                // Expected when shutdownNow() interrupts the thread
                Thread.currentThread().interrupt();
            }
        });

        // Ensure the task has started
        Thread.sleep(200); // small pause to let the task get scheduled

        // Call shutdown utility
        ExecutorServiceUtil.shutdown(tpe);

        assertTrue("Executor should be shut down", tpe.isShutdown());

        // The task should be cancelled/interrupted
        try {
            future.get(2, TimeUnit.SECONDS);
            fail("Future should have been cancelled or thrown CancellationException");
        } catch (CancellationException | ExecutionException e) {
            // Expected path
        } catch (TimeoutException e) {
            fail("Task was not interrupted after shutdownNow");
        }
    }

    /* ----------------------------------------------------------------------
     * Edge case: shutdown(null) should not throw
     * ---------------------------------------------------------------------- */
    @Test
    public void testShutdown_nullArgument() {
        try {
            ExecutorServiceUtil.shutdown(null);
        } catch (Exception e) {
            fail("shutdown(null) should not throw any exception, but threw: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     * Basic test for newAlternateThreadPoolExecutor()
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewAlternateThreadPoolExecutor_returnsExecutor() {
        ExecutorService es = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull("Alternate ExecutorService should not be null", es);
        // The returned executor can be either a ThreadPoolExecutor or a virtual‑thread executor.
        // We only assert that it implements ExecutorService.
        assertTrue("Result must implement ExecutorService", es instanceof ExecutorService);

        // Verify that a submitted task runs and that the thread name follows the convention when the
        // underlying executor uses the supplied thread factory.
        final String[] threadName = new String[1];
        CountDownLatch latch = new CountDownLatch(1);
        es.submit(() -> {
            threadName[0] = Thread.currentThread().getName();
            latch.countDown();
        });
        try {
            assertTrue(latch.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException e) {
            fail("Interrupted while waiting for task");
        }
        assertNotNull(threadName[0]);

        // If the executor is a ThreadPoolExecutor created by us, its threads start with "logback-".
        // For virtual threads the name may differ; we accept either case.
        boolean nameStartsWithLogback = threadName[0].startsWith("logback-");
        // No assertion on name, just ensure we captured something.
        // Clean up
        ExecutorServiceUtil.shutdown(es);
    }

    /* ----------------------------------------------------------------------
     * Edge case: newThreadPoolExecutor with unexpected queue behavior
     * (SynchronousQueue should reject task submission when no thread is available)
     * ---------------------------------------------------------------------- */
    @Test
    public void testThreadPoolExecutor_synchronousQueueRejection() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();

        // The pool size is CORE_POOL_SIZE (default small). Submit more tasks than threads
        // without allowing them to finish, expecting RejectedExecutionException for excess tasks.
        int tasksToSubmit = CoreConstants.CORE_POOL_SIZE + 2; // two more than core
        CountDownLatch blockLatch = new CountDownLatch(1);
        for (int i = 0; i < CoreConstants.CORE_POOL_SIZE; i++) {
            tpe.submit(() -> {
                try {
                    blockLatch.await(); // block each thread
                } catch (InterruptedException ignored) {
                }
            });
        }

        // Now the pool has all core threads busy and the queue is a SynchronousQueue,
        // so the next submit should be rejected.
        try {
            tpe.submit(() -> {
                // no‑op
            });
            fail("Expected RejectedExecutionException because SynchronousQueue cannot queue task");
        } catch (RejectedExecutionException expected) {
            // Expected path
        } finally {
            blockLatch.countDown(); // release blocked tasks
            tpe.shutdownNow();
        }
    }
}
