package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    /** Keep track of executors created during tests so we can shut them down in @After */
    private final List<ExecutorService> executorsToShutdown = new ArrayList<>();

    @After
    public void tearDown() {
        for (ExecutorService es : executorsToShutdown) {
            if (es != null && !es.isShutdown()) {
                es.shutdownNow();
            }
        }
        executorsToShutdown.clear();
    }

    /** Helper to register an executor for later shutdown */
    private void register(ExecutorService es) {
        executorsToShutdown.add(es);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for newScheduledExecutorService()                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewScheduledExecutorService_basicProperties() {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        register(ses);

        assertTrue("Should be a ScheduledThreadPoolExecutor",
                ses instanceof ScheduledThreadPoolExecutor);

        ScheduledThreadPoolExecutor ste = (ScheduledThreadPoolExecutor) ses;
        assertEquals("Core pool size must match constant",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, ste.getCorePoolSize());

        // Verify that the thread factory creates daemon threads with proper naming
        ThreadFactory tf = ste.getThreadFactory();
        Thread testThread = tf.newThread(() -> {});
        assertTrue("Threads created by factory must be daemon", testThread.isDaemon());
        assertTrue("Thread name must start with logback-",
                testThread.getName().startsWith("logback-"));
    }

    @Test
    public void testNewScheduledExecutorService_executesTask() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        register(ses);

        Callable<String> task = () -> "done";
        Future<String> future = ses.submit(task);
        assertEquals("Task should return expected value", "done", future.get(2, TimeUnit.SECONDS));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for newThreadPoolExecutor()                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewThreadPoolExecutor_basicProperties() {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        register(tpe);

        assertEquals("Core pool size must match constant",
                CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals("Maximum pool size must match constant",
                CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // Queue type must be SynchronousQueue
        assertTrue("Work queue should be a SynchronousQueue",
                tpe.getQueue() instanceof SynchronousQueue);

        // Verify thread factory behavior (daemon + naming)
        ThreadFactory tf = tpe.getThreadFactory();
        Thread testThread = tf.newThread(() -> {});
        assertTrue("Factory should create daemon threads", testThread.isDaemon());
        assertTrue("Thread name should start with logback-",
                testThread.getName().startsWith("logback-"));
    }

    @Test
    public void testNewThreadPoolExecutor_executesTask() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        register(tpe);

        Future<Integer> future = tpe.submit(() -> 42);
        assertEquals("Task should compute 42", Integer.valueOf(42), future.get(2, TimeUnit.SECONDS));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for deprecated newExecutorService()                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewExecutorService_delegatesToThreadPoolExecutor() {
        ExecutorService es = ExecutorServiceUtil.newExecutorService();
        register(es);

        // The returned instance should be a ThreadPoolExecutor (the same implementation used by newThreadPoolExecutor)
        assertTrue("newExecutorService should return a ThreadPoolExecutor",
                es instanceof ThreadPoolExecutor);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for shutdown(ExecutorService)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testShutdown_nonNullExecutor() throws Exception {
        ExecutorService es = Executors.newSingleThreadExecutor();
        // Register for later cleanup only if shutdown fails
        // (we will shut it down explicitly in the test)
        Future<Integer> future = es.submit(() -> {
            Thread.sleep(5000); // long running task
            return 1;
        });

        // call shutdown now
        ExecutorServiceUtil.shutdown(es);

        // The executor should be shutdown immediately
        assertTrue(es.isShutdown());

        // The submitted task should be cancelled
        assertTrue(future.isCancelled() || future.isDone());

        // No need to add to global shutdown list because we already shut it down
    }

    @Test
    public void testShutdown_nullExecutorDoesNotThrow() {
        // Should simply return without throwing any exception
        ExecutorServiceUtil.shutdown(null);
    }

    @Test
    public void testShutdown_multipleCallsIdempotent() {
        ExecutorService es = Executors.newFixedThreadPool(1);
        register(es);
        // first call
        ExecutorServiceUtil.shutdown(es);
        // second call – must not throw
        ExecutorServiceUtil.shutdown(es);
        assertTrue(es.isShutdown());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for newAlternateThreadPoolExecutor()                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNewAlternateThreadPoolExecutor_fallbackWhenVirtualNotAvailable() {
        // In the test environment we cannot guarantee JDK21 with virtual threads,
        // so we verify that a non‑null ExecutorService is always returned
        ExecutorService es = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        register(es);

        assertNotNull("Executor must not be null", es);
        // The fallback implementation returns a ThreadPoolExecutor
        assertTrue(es instanceof ThreadPoolExecutor);
    }

    @Test
    public void testNewAlternateThreadPoolExecutor_executesTask() throws Exception {
        ExecutorService es = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        register(es);

        Future<String> future = es.submit(() -> "alt");
        assertEquals("alt", future.get(2, TimeUnit.SECONDS));
    }

    /* --------------------------------------------------------------------- */
    /*  Edge case: Verify daemon flag and naming for threads created by   */
    /*  the shared thread factory used by both executors.                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testThreadFactoryCreatesDistinctDaemonThreadsWithIncrementalNames() {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        register(tpe);
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        register(ses);

        ThreadFactory tf1 = tpe.getThreadFactory();
        ThreadFactory tf2 = ((ScheduledThreadPoolExecutor) ses).getThreadFactory();

        Thread t1 = tf1.newThread(() -> {});
        Thread t2 = tf2.newThread(() -> {});
        Thread t3 = tf1.newThread(() -> {});

        assertTrue(t1.isDaemon());
        assertTrue(t2.isDaemon());
        assertTrue(t3.isDaemon());

        // Names should be sequential: logback-1, logback-2, logback-3 …
        assertEquals("logback-1", t1.getName());
        assertEquals("logback-2", t2.getName());
        assertEquals("logback-3", t3.getName());
    }
}
