package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    // Keep references to executors created during tests so we can shut them down in @After
    private final List<ExecutorService> executorsToShutdown = new CopyOnWriteArrayList<>();

    @After
    public void tearDown() {
        for (ExecutorService es : executorsToShutdown) {
            if (es != null && !es.isShutdown()) {
                es.shutdownNow();
            }
        }
        executorsToShutdown.clear();
    }

    @Test
    public void testNewScheduledExecutorService() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        executorsToShutdown.add(ses);

        assertTrue("Should be a ScheduledThreadPoolExecutor",
                ses instanceof ScheduledThreadPoolExecutor);
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) ses;

        assertEquals("Core pool size must match CoreConstants",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize());

        // Submit a task and capture thread details
        final String[] threadName = new String[1];
        final boolean[] isDaemon = new boolean[1];

        Callable<Void> task = () -> {
            Thread t = Thread.currentThread();
            threadName[0] = t.getName();
            isDaemon[0] = t.isDaemon();
            return null;
        };

        Future<Void> future = ses.submit(task);
        future.get(5, TimeUnit.SECONDS);

        assertThat("Thread name must follow logback-<num> pattern",
                threadName[0], matchesPattern("logback-\\d+"));
        assertTrue("Thread created by the factory must be daemon", isDaemon[0]);
    }

    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToShutdown.add(tpe);

        assertEquals("Core pool size must match CoreConstants",
                CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals("Maximum pool size must match CoreConstants",
                CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // Submit a task and capture thread details
        final CountDownLatch latch = new CountDownLatch(1);
        final String[] threadName = new String[1];
        final boolean[] isDaemon = new boolean[1];

        tpe.submit(() -> {
            Thread t = Thread.currentThread();
            threadName[0] = t.getName();
            isDaemon[0] = t.isDaemon();
            latch.countDown();
        });

        assertTrue("Task should complete within timeout", latch.await(5, TimeUnit.SECONDS));

        assertThat("Thread name must follow logback-<num> pattern",
                threadName[0], matchesPattern("logback-\\d+"));
        assertTrue("Thread created by the factory must be daemon", isDaemon[0]);
    }

    @Test
    public void testNewExecutorServiceDelegatesToThreadPool() {
        ExecutorService es = ExecutorServiceUtil.newExecutorService();
        executorsToShutdown.add(es);
        assertTrue("newExecutorService should return a ThreadPoolExecutor",
                es instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) es;
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());
    }

    @Test
    public void testNewAlternateThreadPoolExecutor() {
        ExecutorService es = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        executorsToShutdown.add(es);
        assertTrue("newAlternateThreadPoolExecutor should return a ThreadPoolExecutor",
                es instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) es;
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());
    }

    @Test
    public void testShutdownWithNull() {
        // Should be a no‑op and not throw any exception
        ExecutorServiceUtil.shutdown(null);
    }

    @Test
    public void testShutdownNonNullExecutor() throws Exception {
        ExecutorService exec = Executors.newSingleThreadExecutor();
        executorsToShutdown.add(exec);

        // Verify it is running before shutdown
        assertFalse(exec.isShutdown());

        ExecutorServiceUtil.shutdown(exec);
        assertTrue("Executor should be shut down after shutdown call", exec.isShutdown());

        // Idempotent call – second shutdown should not throw
        ExecutorServiceUtil.shutdown(exec);
        assertTrue(exec.isShutdown());
    }

    @Test
    public void testShutdownNowEffect() throws Exception {
        // Create a thread pool that will block on a latch
        CountDownLatch taskLatch = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(1);
        executorsToShutdown.add(exec);

        exec.submit(() -> {
            try {
                taskLatch.await(); // block forever until we count down
            } catch (InterruptedException ignored) {
                // Expected when shutdownNow interrupts the thread
            }
        });

        // Give the task a moment to start and block
        Thread.sleep(100);

        ExecutorServiceUtil.shutdown(exec);
        assertTrue("Executor should report shutdown after shutdownNow", exec.isShutdown());

        // The blocked task should be interrupted; we verify by checking that the pool terminates quickly
        exec.awaitTermination(2, TimeUnit.SECONDS);
        assertTrue("Executor should terminate after shutdownNow", exec.isTerminated());
    }
}
