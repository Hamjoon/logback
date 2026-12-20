package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    // Hold executors created during tests so we can shut them down after each test.
    private ExecutorService[] executors = new ExecutorService[0];

    private void register(ExecutorService exec) {
        ExecutorService[] tmp = new ExecutorService[executors.length + 1];
        System.arraycopy(executors, 0, tmp, 0, executors.length);
        tmp[executors.length] = exec;
        executors = tmp;
    }

    @After
    public void tearDown() {
        for (ExecutorService exec : executors) {
            if (exec != null && !exec.isShutdown()) {
                exec.shutdownNow();
            }
        }
        executors = new ExecutorService[0];
    }

    @Test
    public void testNewThreadPoolExecutorProperties() {
        ThreadPoolExecutor exec = ExecutorServiceUtil.newThreadPoolExecutor();
        register(exec);

        // Verify core and max pool sizes match CoreConstants
        assertEquals(CoreConstants.CORE_POOL_SIZE, exec.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, exec.getMaximumPoolSize());

        // Verify the work queue is a SynchronousQueue
        assertTrue(exec.getQueue() instanceof SynchronousQueue);

        // Verify the thread factory creates daemon threads with proper naming
        ThreadFactory tf = exec.getThreadFactory();
        Runnable dummy = () -> { /* no‑op */ };
        Thread t1 = tf.newThread(dummy);
        Thread t2 = tf.newThread(dummy);

        assertTrue("Thread should be daemon", t1.isDaemon());
        assertTrue("Thread should be daemon", t2.isDaemon());

        assertEquals("logback-1", t1.getName());
        assertEquals("logback-2", t2.getName());
    }

    @Test
    public void testNewScheduledExecutorServiceProperties() {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        register(ses);

        // The returned object is a ScheduledThreadPoolExecutor
        assertTrue(ses instanceof ScheduledThreadPoolExecutor);
        ScheduledThreadPoolExecutor ste = (ScheduledThreadPoolExecutor) ses;

        // Verify core pool size matches the constant
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, ste.getCorePoolSize());

        // Verify the thread factory behaves like the one used for plain thread pools
        ThreadFactory tf = ste.getThreadFactory();
        Thread t = tf.newThread(() -> { });
        assertTrue(t.isDaemon());
        assertEquals("logback-1", t.getName());
    }

    @Test
    public void testShutdownWithNonNullExecutor() throws InterruptedException {
        // Create a simple executor that will stay alive until we shut it down
        ExecutorService exec = Executors.newSingleThreadExecutor();
        register(exec);

        assertFalse(exec.isShutdown());

        // Invoke the utility shutdown method
        ExecutorServiceUtil.shutdown(exec);

        // After shutdownNow the executor must report being shut down
        assertTrue(exec.isShutdown());

        // Await termination to ensure the threads really stopped (timeout short because we called shutdownNow)
        exec.awaitTermination(2, TimeUnit.SECONDS);
        assertTrue(exec.isTerminated());
    }

    @Test
    public void testShutdownWithNullExecutorDoesNotThrow() {
        // Should simply return without any exception
        ExecutorServiceUtil.shutdown(null);
    }

    @Test
    public void testNewExecutorServiceDelegatesToThreadPoolExecutor() {
        ExecutorService exec = ExecutorServiceUtil.newExecutorService(); // deprecated but still functional
        register(exec);

        // It should be a ThreadPoolExecutor with the same configuration as newThreadPoolExecutor()
        assertTrue(exec instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) exec;

        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());
        assertTrue(tpe.getQueue() instanceof SynchronousQueue);
    }

    @Test
    public void testNewAlternateThreadPoolExecutorDelegatesToThreadPoolExecutor() {
        ExecutorService exec = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        register(exec);

        // Should also be a ThreadPoolExecutor with identical configuration
        assertTrue(exec instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) exec;

        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());
        assertTrue(tpe.getQueue() instanceof SynchronousQueue);
    }

    @Test
    public void testThreadFactoryProducesDistinctThreadsAcrossExecutors() {
        // First executor
        ThreadPoolExecutor exec1 = ExecutorServiceUtil.newThreadPoolExecutor();
        register(exec1);
        ThreadFactory tf1 = exec1.getThreadFactory();

        // Second executor
        ThreadPoolExecutor exec2 = ExecutorServiceUtil.newThreadPoolExecutor();
        register(exec2);
        ThreadFactory tf2 = exec2.getThreadFactory();

        Thread t1 = tf1.newThread(() -> { });
        Thread t2 = tf2.newThread(() -> { });

        // Each factory should start its own numbering at 1
        assertEquals("logback-1", t1.getName());
        assertEquals("logback-1", t2.getName());

        // The two threads must be distinct objects
        assertNotSame(t1, t2);
    }
}
