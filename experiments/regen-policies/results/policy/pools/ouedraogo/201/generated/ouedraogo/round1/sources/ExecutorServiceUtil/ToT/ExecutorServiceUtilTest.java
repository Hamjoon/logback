package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    /** Keep references to executors created during tests so they can be cleanly shut down. */
    private final List<ExecutorService> executorsToShutdown = new ArrayList<>();

    /** Helper that registers an executor for later shutdown in @After. */
    private void register(ExecutorService es) {
        if (es != null) {
            executorsToShutdown.add(es);
        }
    }

    @After
    public void tearDown() {
        for (ExecutorService es : executorsToShutdown) {
            try {
                es.shutdownNow();
                es.awaitTermination(2, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        executorsToShutdown.clear();
    }

    /**
     * Verify that the scheduled executor service created by {@code newScheduledExecutorService()}
     * has the expected pool size, creates daemon threads, and names them according to the
     * {@code THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE} policy.
     */
    @Test
    public void testNewScheduledExecutorService_threadFactoryBehaviour() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        register(ses);

        // The pool size should match the constant defined in CoreConstants
        assertEquals("Pool size must equal CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE",
                CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE,
                ((ScheduledThreadPoolExecutor) ses).getCorePoolSize());

        // Submit a simple task that returns the executing thread
        Future<Thread> future = ses.submit(() -> Thread.currentThread());
        Thread t = future.get(2, TimeUnit.SECONDS);

        // Thread must be a daemon thread
        assertTrue("Threads created by the factory must be daemon", t.isDaemon());

        // Thread name must start with "logback-" and end with a positive integer
        assertTrue("Thread name must follow the pattern logback-<number>",
                t.getName().matches("^logback-\\d+$"));
    }

    /**
     * Verify that {@code newThreadPoolExecutor()} creates a {@link ThreadPoolExecutor}
     * with the correct core size, maximum size, keep‑alive time, and that core threads are
     * allowed to time out.
     */
    @Test
    public void testNewThreadPoolExecutor_configuration() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        register(tpe);

        // Core size must equal the constant
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());

        // Maximum size = core size + 1 (as per implementation comment)
        assertEquals(CoreConstants.CORE_POOL_SIZE + 1, tpe.getMaximumPoolSize());

        // Keep‑alive must be 100 ms (converted to nanoseconds for comparison)
        assertEquals(100L, tpe.getKeepAliveTime(TimeUnit.MILLISECONDS));

        // Core threads are allowed to time out
        assertTrue("Core threads must be allowed to time out", tpe.allowsCoreThreadTimeOut());

        // Verify thread factory behaviour (daemon + naming) with a submitted task
        Future<Thread> future = tpe.submit(() -> Thread.currentThread());
        Thread worker = future.get(2, TimeUnit.SECONDS);
        assertTrue("Worker thread must be daemon", worker.isDaemon());
        assertTrue("Worker thread name must match logback-<n>",
                worker.getName().matches("^logback-\\d+$"));
    }

    /**
     * The deprecated {@code newExecutorService()} should delegate to {@code newThreadPoolExecutor()}.
     * This test checks that the returned executor has the same configuration as a freshly created
     * ThreadPoolExecutor.
     */
    @Test
    public void testNewExecutorService_delegatesToThreadPoolExecutor() throws Exception {
        ExecutorService es = ExecutorServiceUtil.newExecutorService(); // deprecated method
        register(es);
        assertTrue(es instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) es;

        // Re‑create a fresh executor via the non‑deprecated method for comparison
        ThreadPoolExecutor reference = ExecutorServiceUtil.newThreadPoolExecutor();
        register(reference);

        // Compare the essential configuration values
        assertEquals(reference.getCorePoolSize(), tpe.getCorePoolSize());
        assertEquals(reference.getMaximumPoolSize(), tpe.getMaximumPoolSize());
        assertEquals(reference.getKeepAliveTime(TimeUnit.MILLISECONDS),
                tpe.getKeepAliveTime(TimeUnit.MILLISECONDS));
        assertEquals(reference.allowsCoreThreadTimeOut(), tpe.allowsCoreThreadTimeOut());
    }

    /**
     * Verify that {@code shutdown(ExecutorService)} shuts down the service immediately
     * and is safe when the argument is {@code null}.
     */
    @Test
    public void testShutdown_behavior() throws Exception {
        // Normal shutdown case
        ExecutorService es = Executors.newSingleThreadExecutor();
        // keep reference to shut it down via utility method
        es.submit(() -> {
            // simulate some work
            Thread.sleep(50);
            return null;
        });
        // Ensure the task has started
        Thread.sleep(10);
        ExecutorServiceUtil.shutdown(es);
        // After shutdownNow, the executor must report shutdown
        assertTrue(es.isShutdown());

        // Await termination to make sure it really stopped
        assertTrue(es.awaitTermination(2, TimeUnit.SECONDS));

        // Edge case: null argument must not throw
        ExecutorServiceUtil.shutdown(null);
    }

    /**
     * {@code newAlternateThreadPoolExecutor()} is intended to return the same kind of executor
     * as {@code newThreadPoolExecutor()}. This test confirms that the returned executor behaves
     * identically (configuration and thread‑factory semantics).
     */
    @Test
    public void testNewAlternateThreadPoolExecutor_behaviour() throws Exception {
        ExecutorService alt = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        register(alt);
        assertTrue(alt instanceof ThreadPoolExecutor);
        ThreadPoolExecutor altTpe = (ThreadPoolExecutor) alt;

        ThreadPoolExecutor ref = ExecutorServiceUtil.newThreadPoolExecutor();
        register(ref);

        // Verify configuration parity
        assertEquals(ref.getCorePoolSize(), altTpe.getCorePoolSize());
        assertEquals(ref.getMaximumPoolSize(), altTpe.getMaximumPoolSize());
        assertEquals(ref.getKeepAliveTime(TimeUnit.MILLISECONDS),
                altTpe.getKeepAliveTime(TimeUnit.MILLISECONDS));
        assertEquals(ref.allowsCoreThreadTimeOut(), altTpe.allowsCoreThreadTimeOut());

        // Verify that a task runs on a daemon thread with the proper naming scheme
        Future<String> nameFuture = alt.submit(() -> Thread.currentThread().getName());
        String threadName = nameFuture.get(2, TimeUnit.SECONDS);
        assertTrue(threadName.matches("^logback-\\d+$"));
    }

    /**
     * Additional sanity check: ensure that the thread factory used by the executors
     * produces distinct thread numbers across multiple creations.
     */
    @Test
    public void testThreadFactory_producesIncreasingThreadNumbers() throws Exception {
        ScheduledExecutorService ses1 = ExecutorServiceUtil.newScheduledExecutorService();
        ScheduledExecutorService ses2 = ExecutorServiceUtil.newScheduledExecutorService();
        register(ses1);
        register(ses2);

        Future<String> name1 = ses1.submit(() -> Thread.currentThread().getName());
        Future<String> name2 = ses2.submit(() -> Thread.currentThread().getName());

        int n1 = Integer.parseInt(name1.get(2, TimeUnit.SECONDS).replace("logback-", ""));
        int n2 = Integer.parseInt(name2.get(2, TimeUnit.SECONDS).replace("logback-", ""));

        // The second thread number must be greater than the first one because the
        // factory's AtomicInteger is shared.
        assertTrue("Thread numbers must be monotonically increasing", n2 > n1);
    }
}
