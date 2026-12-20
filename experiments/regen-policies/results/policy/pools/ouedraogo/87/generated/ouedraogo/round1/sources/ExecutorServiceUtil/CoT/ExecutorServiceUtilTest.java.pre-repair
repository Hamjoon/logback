package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    // Hold executors created during tests so we can shut them down in @After
    private ExecutorService[] executors = new ExecutorService[0];

    private void registerExecutor(ExecutorService es) {
        ExecutorService[] tmp = new ExecutorService[executors.length + 1];
        System.arraycopy(executors, 0, tmp, 0, executors.length);
        tmp[executors.length] = es;
        executors = tmp;
    }

    @After
    public void tearDown() {
        for (ExecutorService es : executors) {
            if (es != null && !es.isShutdown()) {
                es.shutdownNow();
            }
        }
        executors = new ExecutorService[0];
    }

    /**
     * Verify that a ScheduledExecutorService is created with the expected core pool size
     * and that its threads are daemon and correctly named.
     */
    @Test
    public void testNewScheduledExecutorService_basic() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        registerExecutor(ses);

        assertTrue("Should be a ScheduledThreadPoolExecutor",
                ses instanceof ScheduledThreadPoolExecutor);
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) ses;
        assertEquals("Core pool size must match constant",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE,
                stpe.getCorePoolSize());

        // Submit a task that returns the executing thread
        Future<Thread> future = ses.submit(() -> Thread.currentThread());
        Thread t = future.get(5, TimeUnit.SECONDS);
        assertTrue("Thread created by factory must be daemon", t.isDaemon());
        assertTrue("Thread name must start with logback-",
                t.getName().startsWith("logback-"));
    }

    /**
     * Verify that a ThreadPoolExecutor is created with the expected core / max pool sizes
     * and that its threads are daemon and correctly named.
     */
    @Test
    public void testNewThreadPoolExecutor_basic() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        registerExecutor(tpe);

        assertEquals("Core pool size must match constant",
                CoreConstants.CORE_POOL_SIZE,
                tpe.getCorePoolSize());
        assertEquals("Maximum pool size must match constant",
                CoreConstants.MAX_POOL_SIZE,
                tpe.getMaximumPoolSize());

        // The executor uses a SynchronousQueue – submitting a task forces a new thread creation
        Future<Thread> future = tpe.submit(() -> Thread.currentThread());
        Thread t = future.get(5, TimeUnit.SECONDS);
        assertTrue("Thread created by factory must be daemon", t.isDaemon());
        assertTrue("Thread name must start with logback-",
                t.getName().startsWith("logback-"));
    }

    /**
     * The deprecated {@code newExecutorService()} should delegate to {@code newThreadPoolExecutor()}.
     */
    @Test
    public void testNewExecutorService_deprecated() throws Exception {
        ExecutorService es = ExecutorServiceUtil.newExecutorService();
        registerExecutor(es);
        assertTrue("newExecutorService should return a ThreadPoolExecutor",
                es instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) es;
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());
    }

    /**
     * Verify that the alternate factory also returns a ThreadPoolExecutor with the same
     * configuration as the primary factory.
     */
    @Test
    public void testNewAlternateThreadPoolExecutor_basic() throws Exception {
        ExecutorService es = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        registerExecutor(es);
        assertTrue(es instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) es;
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());
    }

    /**
     * shutdown(ExecutorService) must call shutdownNow() when the argument is non‑null.
     */
    @Test
    public void testShutdown_nonNull() {
        ExecutorService es = Executors.newSingleThreadExecutor();
        // keep reference for later verification; we do not register it because shutdownNow will terminate it
        ExecutorServiceUtil.shutdown(es);
        assertTrue("Executor should be shut down after shutdownNow()", es.isShutdown());
    }

    /**
     * shutdown(null) must be a no‑op and must not throw any exception.
     */
    @Test
    public void testShutdown_null() {
        // Should not throw NPE
        ExecutorServiceUtil.shutdown(null);
        // nothing to assert – test passes if no exception is thrown
    }

    /**
     * Verify that the shared thread factory creates daemon threads and increments the
     * thread number suffix. The test checks the naming pattern for two successive tasks.
     */
    @Test
    public void testThreadFactoryDaemonAndNamingSequence() throws Exception {
        // First executor
        ExecutorService exec1 = ExecutorServiceUtil.newThreadPoolExecutor();
        registerExecutor(exec1);
        Future<Thread> f1 = exec1.submit(() -> Thread.currentThread());
        Thread t1 = f1.get(5, TimeUnit.SECONDS);
        String name1 = t1.getName();

        // Second executor
        ExecutorService exec2 = ExecutorServiceUtil.newThreadPoolExecutor();
        registerExecutor(exec2);
        Future<Thread> f2 = exec2.submit(() -> Thread.currentThread());
        Thread t2 = f2.get(5, TimeUnit.SECONDS);
        String name2 = t2.getName();

        assertTrue("First thread name must start with logback-", name1.startsWith("logback-"));
        assertTrue("Second thread name must start with logback-", name2.startsWith("logback-"));
        // Extract numeric suffixes
        int num1 = Integer.parseInt(name1.substring("logback-".length()));
        int num2 = Integer.parseInt(name2.substring("logback-".length()));
        assertTrue("Thread numbers should be increasing", num2 > num1);
    }
}
