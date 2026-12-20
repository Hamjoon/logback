package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    /**
     * Verify that the {@link ExecutorServiceUtil#newScheduledExecutorService()} creates a
     * {@link ScheduledThreadPoolExecutor} with the expected core pool size and that its
     * {@link ThreadFactory} produces daemon threads whose names start with "logback-".
     */
    @Test
    public void testNewScheduledExecutorService() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        assertNotNull(ses);
        assertTrue(ses instanceof ScheduledThreadPoolExecutor);

        ScheduledThreadPoolExecutor ste = (ScheduledThreadPoolExecutor) ses;
        // core pool size must match the constant defined in CoreConstants
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, ste.getCorePoolSize());

        // submit two tasks and capture the threads they run on
        Callable<Thread> task = Thread::currentThread;
        Future<Thread> f1 = ste.submit(task);
        Future<Thread> f2 = ste.submit(task);
        Thread t1 = f1.get(5, TimeUnit.SECONDS);
        Thread t2 = f2.get(5, TimeUnit.SECONDS);

        // both threads must be daemon
        assertTrue("Thread should be daemon", t1.isDaemon());
        assertTrue("Thread should be daemon", t2.isDaemon());

        // names must follow the pattern "logback-<number>"
        assertTrue(t1.getName().startsWith("logback-"));
        assertTrue(t2.getName().startsWith("logback-"));
        // the numeric part must be different for the two threads
        assertNotEquals(t1.getName(), t2.getName());

        // clean up
        ste.shutdownNow();
        assertTrue(ste.awaitTermination(5, TimeUnit.SECONDS));
    }

    /**
     * Verify that {@link ExecutorServiceUtil#newThreadPoolExecutor()} creates a
     * {@link ThreadPoolExecutor} with the expected configuration.
     */
    @Test
    public void testNewThreadPoolExecutor() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        assertNotNull(tpe);

        // core pool size must be CORE_POOL_SIZE
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());

        // maximum pool size must be CORE_POOL_SIZE + 1
        assertEquals(CoreConstants.CORE_POOL_SIZE + 1, tpe.getMaximumPoolSize());

        // keep‑alive time must be 100 ms
        assertEquals(100L, tpe.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // core threads are allowed to time‑out
        assertTrue(tpe.allowsCoreThreadTimeOut());

        // queue must be a LinkedBlockingQueue
        assertTrue(tpe.getQueue() instanceof LinkedBlockingQueue);

        // thread factory must produce daemon threads with the correct naming scheme
        Callable<Thread> task = Thread::currentThread;
        Future<Thread> future = tpe.submit(task);
        Thread worker = future.get(5, TimeUnit.SECONDS);
        assertTrue("Thread should be daemon", worker.isDaemon());
        assertTrue(worker.getName().startsWith("logback-"));

        // clean up
        tpe.shutdownNow();
        assertTrue(tpe.awaitTermination(5, TimeUnit.SECONDS));
    }

    /**
     * The deprecated {@code newExecutorService()} should delegate to {@code newThreadPoolExecutor()}.
     */
    @Test
    public void testNewExecutorServiceDelegates() {
        ExecutorService es1 = ExecutorServiceUtil.newExecutorService();
        ExecutorService es2 = ExecutorServiceUtil.newThreadPoolExecutor();

        assertNotNull(es1);
        assertNotNull(es2);
        // both must be instances of ThreadPoolExecutor
        assertTrue(es1 instanceof ThreadPoolExecutor);
        assertTrue(es2 instanceof ThreadPoolExecutor);
        // they should be distinct objects
        assertNotSame(es1, es2);
    }

    /**
     * {@link ExecutorServiceUtil#newAlternateThreadPoolExecutor()} currently returns the same
     * implementation as {@code newThreadPoolExecutor()}. Verify that it returns a functioning
     * {@link ThreadPoolExecutor}.
     */
    @Test
    public void testNewAlternateThreadPoolExecutor() throws Exception {
        ExecutorService alt = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull(alt);
        assertTrue(alt instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) alt;

        // basic sanity check – submit a task and get the result
        Future<String> f = tpe.submit(() -> "ok");
        assertEquals("ok", f.get(2, TimeUnit.SECONDS));

        // clean up
        tpe.shutdownNow();
        assertTrue(tpe.awaitTermination(5, TimeUnit.SECONDS));
    }

    /**
     * Verify that {@link ExecutorServiceUtil#shutdown(ExecutorService)} shuts down a non‑null
     * executor and that passing {@code null} does not throw.
     */
    @Test
    public void testShutdown() throws Exception {
        // non‑null executor
        ThreadPoolExecutor executor = ExecutorServiceUtil.newThreadPoolExecutor();
        executor.submit(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ignored) {
                // expected when shutdownNow is called
            }
        });
        // invoke shutdown
        ExecutorServiceUtil.shutdown(executor);
        // executor must be in shutdown state
        assertTrue(executor.isShutdown());

        // await termination to ensure the task was cancelled
        assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));

        // null executor – should be a no‑op and not throw
        ExecutorServiceUtil.shutdown(null);
    }
}
