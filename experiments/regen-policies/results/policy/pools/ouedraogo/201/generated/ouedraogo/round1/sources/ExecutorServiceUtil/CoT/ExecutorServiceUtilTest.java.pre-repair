package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    /** keep track of executors created during the tests so that we can shut them down */
    private final List<ExecutorService> executorsToShutdown = new ArrayList<>();

    /** Helper to shut down all executors after each test method */
    @After
    public void tearDown() {
        for (ExecutorService es : executorsToShutdown) {
            if (es != null && !es.isShutdown()) {
                es.shutdownNow();
            }
        }
        executorsToShutdown.clear();
    }

    /* --------------------------------------------------------------
     *  Public methods of ExecutorServiceUtil (extracted)
     * --------------------------------------------------------------
     *
     * static public ScheduledExecutorService newScheduledExecutorService()
     * static public ExecutorService          newExecutorService()
     * static public ThreadPoolExecutor      newThreadPoolExecutor()
     * static public void                    shutdown(ExecutorService executorService)
     * static public ExecutorService          newAlternateThreadPoolExecutor()
     *
     */

    /** --------------------------------------------------------------
     *  Basic test for newScheduledExecutorService()
     * -------------------------------------------------------------- */
    @Test
    public void testNewScheduledExecutorService_basic() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        assertNotNull("ScheduledExecutorService must not be null", ses);
        executorsToShutdown.add(ses);

        // Verify core pool size matches the constant
        if (ses instanceof ScheduledThreadPoolExecutor) {
            ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) ses;
            assertEquals("Core pool size should match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE",
                    CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize());
        }

        // Submit a simple callable and verify the result
        Callable<String> callable = () -> "ok";
        Future<String> future = ses.submit(callable);
        assertEquals("Callable should return 'ok'", "ok", future.get(2, TimeUnit.SECONDS));
    }

    /** --------------------------------------------------------------
     *  Verify that the thread factory used by newScheduledExecutorService()
     *  creates daemon threads with the expected naming pattern.
     * -------------------------------------------------------------- */
    @Test
    public void testNewScheduledExecutorService_threadFactory() throws Exception {
        // Obtain the private THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE via reflection
        Field factoryField = ExecutorServiceUtil.class.getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        factoryField.setAccessible(true);
        ThreadFactory tf = (ThreadFactory) factoryField.get(null);
        assertNotNull("ThreadFactory should be accessible via reflection", tf);

        // Create two threads directly from the factory
        Thread t1 = tf.newThread(() -> {});
        Thread t2 = tf.newThread(() -> {});

        // Both must be daemon
        assertTrue("Thread created by factory must be daemon", t1.isDaemon());
        assertTrue("Thread created by factory must be daemon", t2.isDaemon());

        // Names must follow the pattern "logback-<number>" and be sequential
        assertTrue("Thread name must start with 'logback-'", t1.getName().startsWith("logback-"));
        assertTrue("Thread name must start with 'logback-'", t2.getName().startsWith("logback-"));
        // Extract numbers
        int n1 = Integer.parseInt(t1.getName().substring("logback-".length()));
        int n2 = Integer.parseInt(t2.getName().substring("logback-".length()));
        assertEquals("Thread numbers must be sequential", n1 + 1, n2);
    }

    /** --------------------------------------------------------------
     *  Basic test for newThreadPoolExecutor()
     * -------------------------------------------------------------- */
    @Test
    public void testNewThreadPoolExecutor_basic() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull("ThreadPoolExecutor must not be null", tpe);
        executorsToShutdown.add(tpe);

        // Core pool size must equal CoreConstants.CORE_POOL_SIZE
        assertEquals("Core pool size should match CoreConstants.CORE_POOL_SIZE",
                CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());

        // Maximum pool size must be CORE_POOL_SIZE + 1
        assertEquals("Maximum pool size should be CORE_POOL_SIZE + 1",
                CoreConstants.CORE_POOL_SIZE + 1, tpe.getMaximumPoolSize());

        // Keep alive time must be 100 ms (as per implementation)
        assertEquals("Keep alive time should be 100 ms",
                100L, tpe.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Core threads must be allowed to time out
        assertTrue("Core threads should be allowed to time out", tpe.allowsCoreThreadTimeOut());

        // Submit a simple task and verify execution
        Future<Integer> future = tpe.submit(() -> 42);
        assertEquals("Task should return 42", Integer.valueOf(42), future.get(2, TimeUnit.SECONDS));
    }

    /** --------------------------------------------------------------
     *  Verify that the deprecated newExecutorService() delegates to
     *  newThreadPoolExecutor().
     * -------------------------------------------------------------- */
    @Test
    public void testNewExecutorService_deprecated() throws Exception {
        ExecutorService es = ExecutorServiceUtil.newExecutorService();
        assertNotNull("ExecutorService must not be null", es);
        executorsToShutdown.add(es);
        assertTrue("newExecutorService should return a ThreadPoolExecutor",
                es instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) es;
        // Same checks as in testNewThreadPoolExecutor_basic()
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.CORE_POOL_SIZE + 1, tpe.getMaximumPoolSize());
        assertEquals(100L, tpe.getKeepAliveTime(TimeUnit.MILLISECONDS));
        assertTrue(tpe.allowsCoreThreadTimeOut());
    }

    /** --------------------------------------------------------------
     *  Test newAlternateThreadPoolExecutor() – currently just forwards to
     *  newThreadPoolExecutor().
     * -------------------------------------------------------------- */
    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        ExecutorService es = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull("Alternate executor must not be null", es);
        executorsToShutdown.add(es);
        assertTrue("newAlternateThreadPoolExecutor should return a ThreadPoolExecutor",
                es instanceof ThreadPoolExecutor);
    }

    /** --------------------------------------------------------------
     *  Edge‑case test for shutdown(null) – should be a no‑op and not throw.
     * -------------------------------------------------------------- */
    @Test
    public void testShutdown_nullExecutor() {
        // No exception should be thrown
        ExecutorServiceUtil.shutdown(null);
    }

    /** --------------------------------------------------------------
     *  Verify shutdown(ExecutorService) actually shuts down the service
     *  and that calling it twice does not cause an exception.
     * -------------------------------------------------------------- */
    @Test
    public void testShutdown_activeExecutor() throws Exception {
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToShutdown.add(executor); // will be shut down again in tearDown, safe

        // Submit a long‑running task (sleep 5 seconds)
        Future<?> future = executor.submit(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException ignored) {
                // Swallow – we expect interruption after shutdownNow()
            }
        });

        // Give the task a moment to start
        Thread.sleep(200);

        // Shutdown now
        ExecutorServiceUtil.shutdown(executor);

        // The executor must report being shut down
        assertTrue("Executor should be shutdown after shutdownNow()", executor.isShutdown());

        // Calling shutdown again must be safe
        ExecutorServiceUtil.shutdown(executor);
        assertTrue("Executor should remain shutdown after second call", executor.isShutdown());

        // The task should be cancelled (interrupted)
        try {
            future.get(2, TimeUnit.SECONDS);
            fail("Expected CancellationException or ExecutionException due to interruption");
        } catch (CancellationException | ExecutionException e) {
            // Expected path – task was cancelled/interrupted
        }
    }

    /** --------------------------------------------------------------
     *  Verify that tasks submitted to the scheduled executor run on daemon
     *  threads created by the custom thread factory.
     * -------------------------------------------------------------- */
    @Test
    public void testScheduledExecutorRunsOnDaemonThread() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        assertNotNull(ses);
        executorsToShutdown.add(ses);

        final List<Thread> observedThreads = Collections.synchronizedList(new ArrayList<>());

        Callable<Void> task = () -> {
            observedThreads.add(Thread.currentThread());
            return null;
        };

        Future<Void> f = ses.schedule(task, 10, TimeUnit.MILLISECONDS);
        f.get(2, TimeUnit.SECONDS); // wait for execution

        assertEquals("Exactly one thread should have executed the task", 1, observedThreads.size());
        Thread execThread = observedThreads.get(0);
        assertTrue("Thread used by scheduled executor must be daemon", execThread.isDaemon());
        assertTrue("Thread name must start with 'logback-'", execThread.getName().startsWith("logback-"));
    }
}
