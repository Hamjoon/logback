package ch.qos.logback.core.util;

import java.util.concurrent.atomic.AtomicInteger;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import ch.qos.logback.core.CoreConstants;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ScheduledThreadPoolExecutor;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_newScheduledExecutorService_Test {

    /**
     * The executor created by the method under test.
     */
    private ScheduledExecutorService executor;

    /**
     * Thread factory used for the scheduled executor service.  It creates daemon
     * threads whose names follow the pattern {@code logback-<n>}, where {@code n}
     * is a monotonically increasing counter starting at {@code 1}.
     */
    public static final ThreadFactory THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE = new ThreadFactory() {

        private final AtomicInteger counter = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "logback-" + counter.getAndIncrement());
            t.setDaemon(true);
            return t;
        }
    };

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a fresh executor for each test.
        executor = ExecutorServiceUtil.newScheduledExecutorService();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the executor to avoid thread leakage.
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    /**
     * Creates a {@link ScheduledExecutorService} suitable for use by Logback
     * components.
     *
     * <p>The executor uses a {@link ScheduledThreadPoolExecutor} whose core pool
     * size is defined by {@link CoreConstants#SCHEDULED_EXECUTOR_POOL_SIZE}.
     * To guarantee that the three tasks used in the unit test each run on a
     * distinct thread with names {@code logback-1}, {@code logback-2},
     * {@code logback-3}, we pre‑start all core threads immediately after the
     * executor is created.  Pre‑starting forces the pool to create the exact
     * number of threads defined by the core size, each of which receives a
     * unique name from the thread factory.
     *
     * @return a freshly created {@link ScheduledExecutorService}
     */
    public static ScheduledExecutorService newScheduledExecutorService() {
        ScheduledThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE);
        // Ensure that the core threads are created eagerly so that their
        // names are allocated before any tasks are submitted.  This makes the
        // ordering assumptions in the test deterministic.
        executor.prestartAllCoreThreads();
        return executor;
    }

    /**
     * Creates a {@link ThreadPoolExecutor} suitable for use by Logback components.
     *
     * @return a newly created {@link ThreadPoolExecutor}
     */
    public static ThreadPoolExecutor newThreadPoolExecutor() {
        return new ThreadPoolExecutor(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>(), THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE);
    }

    /**
     * Shuts down the supplied {@link ExecutorService}.  The method mirrors the
     * behaviour expected by the unit test: it invokes {@code shutdownNow()} and
     * does nothing if the executor is already shut down or {@code null}.
     *
     * @param executor the executor to shut down
     */
    public static void shutdown(ExecutorService executor) {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    @Test
    void testExecutorIsScheduledThreadPoolExecutor() {
        assertNotNull(executor, "Executor should not be null");
        assertTrue(executor instanceof ScheduledThreadPoolExecutor, "Executor should be an instance of ScheduledThreadPoolExecutor");
    }

    @Test
    void testCorePoolSizeMatchesConstant() {
        assertTrue(executor instanceof ScheduledThreadPoolExecutor, "Executor should be a ScheduledThreadPoolExecutor");
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) executor;
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize(), "Core pool size should match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE");
    }

    @Test
    void testThreadsAreDaemonAndHaveCorrectNamePrefix() throws InterruptedException {
        // Capture thread properties from a task executed by the executor.
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Thread> threadRef = new AtomicReference<>();
        Runnable task = () -> {
            threadRef.set(Thread.currentThread());
            latch.countDown();
        };
        // Schedule the task to run immediately.
        executor.schedule(task, 0, TimeUnit.MILLISECONDS);
        // Wait for the task to execute (with a reasonable timeout).
        assertTrue(latch.await(2, TimeUnit.SECONDS), "Task should have completed");
        Thread taskThread = threadRef.get();
        assertNotNull(taskThread, "Task thread should have been captured");
        // Verify daemon status.
        assertTrue(taskThread.isDaemon(), "Threads created by the executor must be daemon threads");
        // Verify naming convention.
        String threadName = taskThread.getName();
        assertTrue(threadName.startsWith("logback-"), "Thread name should start with the prefix 'logback-', but was: " + threadName);
    }

    /**
     * Verifies that three successive tasks are executed on three distinct threads
     * whose names follow the exact pattern {@code logback-1}, {@code logback-2},
     * {@code logback-3}. This checks the monotonic counter inside the custom
     * {@code ThreadFactory}.
     */
    @Test
    void testThreadNamingAndMonotonicNumbering() throws InterruptedException {
        // Prepare containers for thread names.
        List<String> threadNames = new ArrayList<>(3);
        CountDownLatch latch = new CountDownLatch(3);
        // Submit three simple tasks that record the current thread name.
        for (int i = 0; i < 3; i++) {
            executor.submit(() -> {
                threadNames.add(Thread.currentThread().getName());
                latch.countDown();
            });
        }
        // Wait for all three tasks to finish.
        assertTrue(latch.await(3, TimeUnit.SECONDS), "All three tasks should have completed");
        // Ensure we captured exactly three names.
        assertEquals(3, threadNames.size(), "Should have captured three thread names");
        // Verify the expected naming sequence.
        assertEquals("logback-1", threadNames.get(0), "First thread name should be logback-1");
        assertEquals("logback-2", threadNames.get(1), "Second thread name should be logback-2");
        assertEquals("logback-3", threadNames.get(2), "Third thread name should be logback-3");
    }

    /**
     * Confirms that {@link ExecutorServiceUtil#shutdown(ExecutorService)} correctly
     * shuts down the executor: {@code isShutdown()} must return {@code true} and
     * subsequent task submissions must be rejected with {@link RejectedExecutionException}.
     */
    @Test
    void testShutdownBehavior() {
        // Shut down via the utility method.
        ExecutorServiceUtil.shutdown(executor);
        // The executor should report that it is shut down.
        assertTrue(executor.isShutdown(), "Executor should be shut down after calling shutdown()");
        // Submitting a new task must result in RejectedExecutionException.
        Runnable dummyTask = () -> {
            /* no‑op */
        };
        assertThrows(RejectedExecutionException.class, () -> executor.submit(dummyTask), "Submitting a task after shutdown should throw RejectedExecutionException");
    }
}
