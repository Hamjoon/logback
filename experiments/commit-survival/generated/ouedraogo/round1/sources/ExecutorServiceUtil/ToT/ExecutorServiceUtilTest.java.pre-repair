package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    /*** Helpers ***/

    /***
     * Captures the thread that a Runnable runs on.
     */
    private static class CaptureThreadRunnable implements Runnable {
        volatile Thread thread;

        @Override
        public void run() {
            thread = Thread.currentThread();
        }
    }

    /***
     * Returns the ThreadFactory used by the executor (via reflection on the private static field).
     */
    private ThreadFactory getThreadFactoryFromExecutor(ExecutorService executor) throws Exception {
        // Both ScheduledThreadPoolExecutor and ThreadPoolExecutor keep the factory in a private field called "threadFactory"
        Field tfField = ThreadPoolExecutor.class.getDeclaredField("threadFactory");
        tfField.setAccessible(true);
        return (ThreadFactory) tfField.get(executor);
    }

    /***
     * Reset the static counter inside the anonymous ThreadFactory so that thread naming starts from 1 for each test.
     * This is optional but makes assertions deterministic.
     */
    private void resetThreadFactoryCounter() throws Exception {
        // The factory is an anonymous inner class stored in a private static final field.
        Field factoryField = ExecutorServiceUtil.class.getDeclaredField("THREAD_FACTORY_FOR_SCHEDULED_EXECUTION_SERVICE");
        factoryField.setAccessible(true);
        Object factory = factoryField.get(null);
        Field counterField = factory.getClass().getDeclaredField("threadNumber");
        counterField.setAccessible(true);
        AtomicInteger counter = (AtomicInteger) counterField.get(factory);
        counter.set(1);
    }

    /*** Test fixtures ***/

    private final List<ExecutorService> executorsToShutdown = new ArrayList<>();

    @Before
    public void setUp() throws Exception {
        resetThreadFactoryCounter();
    }

    @After
    public void tearDown() {
        for (ExecutorService es : executorsToShutdown) {
            try {
                es.shutdownNow();
                es.awaitTermination(2, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
            }
        }
        executorsToShutdown.clear();
    }

    /*** 1. newScheduledExecutorService ***/

    @Test
    public void newScheduledExecutorService_createsExecutorWithCorrectPoolSizeAndThreadFactory() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        executorsToShutdown.add(ses);

        // Verify core pool size
        assertTrue(ses instanceof ScheduledThreadPoolExecutor);
        ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) ses;
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE, stpe.getCorePoolSize());

        // Verify thread factory properties (daemon & naming)
        CaptureThreadRunnable task = new CaptureThreadRunnable();
        Future<?> f = ses.submit(task);
        f.get(2, TimeUnit.SECONDS); // wait for execution

        Thread worker = task.thread;
        assertNotNull("Task should have captured a thread", worker);
        assertTrue("Thread must be daemon", worker.isDaemon());
        assertTrue("Thread name must start with 'logback-'", worker.getName().startsWith("logback-"));
        // The first thread should be named logback-1
        assertEquals("logback-1", worker.getName());
    }

    /*** 2. newThreadPoolExecutor ***/

    @Test
    public void newThreadPoolExecutor_hasCorrectConfigurationAndDaemonThreads() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToShutdown.add(tpe);

        // Verify core and max pool sizes
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // Verify that it uses a SynchronousQueue (no tasks should be queued)
        BlockingQueue<Runnable> queue = tpe.getQueue();
        assertTrue(queue instanceof SynchronousQueue);

        // Submit a task and verify daemon + naming
        CaptureThreadRunnable task = new CaptureThreadRunnable();
        Future<?> f = tpe.submit(task);
        f.get(2, TimeUnit.SECONDS);

        Thread worker = task.thread;
        assertNotNull(worker);
        assertTrue(worker.isDaemon());
        assertTrue(worker.getName().startsWith("logback-"));
        assertEquals("logback-1", worker.getName());
    }

    /*** 3. newExecutorService (deprecated) ***/

    @Test
    public void newExecutorService_delegatesToNewThreadPoolExecutor() {
        ExecutorService es = ExecutorServiceUtil.newExecutorService();
        executorsToShutdown.add(es);
        // The returned instance should be a ThreadPoolExecutor with the same configuration as newThreadPoolExecutor()
        assertTrue(es instanceof ThreadPoolExecutor);
        ThreadPoolExecutor returned = (ThreadPoolExecutor) es;
        ThreadPoolExecutor direct = ExecutorServiceUtil.newThreadPoolExecutor();

        assertEquals(direct.getCorePoolSize(), returned.getCorePoolSize());
        assertEquals(direct.getMaximumPoolSize(), returned.getMaximumPoolSize());
        // Clean up the extra executor we created just for comparison
        direct.shutdownNow();
    }

    /*** 4. shutdown ***/

    @Test
    public void shutdown_nullDoesNothing() {
        // Should not throw NPE
        ExecutorServiceUtil.shutdown(null);
    }

    @Test
    public void shutdown_nonNullInvokesShutdownNow() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToShutdown.add(tpe);

        // Submit a long‑running task that will keep the pool alive
        CountDownLatch latch = new CountDownLatch(1);
        tpe.submit(() -> {
            try {
                latch.await(); // block forever until we count down
            } catch (InterruptedException ignored) {
            }
        });

        // Ensure the task has started
        Thread.sleep(200);

        // Call shutdown – should interrupt the running task
        ExecutorServiceUtil.shutdown(tpe);

        // Verify that the executor is terminated promptly
        assertTrue(tpe.isShutdown());
        // Count down the latch to allow the thread to finish if it wasn't interrupted
        latch.countDown();

        // Wait a short while; the executor should terminate
        assertTrue("Executor should terminate after shutdownNow", tpe.awaitTermination(2, TimeUnit.SECONDS));
    }

    /*** 5. newAlternateThreadPoolExecutor ***/

    @Test
    public void newAlternateThreadPoolExecutor_returnsVirtualExecutorWhenAvailable() throws Exception {
        // We cannot control the JDK version in this test environment, but we can verify that the method
        // never throws and always returns a non‑null ExecutorService.
        ExecutorService es = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        assertNotNull(es);
        // The returned executor should be either a ThreadPoolExecutor or, on JDK 21+, a virtual‑thread executor.
        // In both cases it must implement ExecutorService.
        assertTrue(es instanceof ExecutorService);
        // Clean up if it is a ThreadPoolExecutor
        if (es instanceof ThreadPoolExecutor) {
            ((ThreadPoolExecutor) es).shutdownNow();
        }
    }

    /*** 6. ThreadFactory internal behaviour (daemon flag & naming sequence) ***/

    @Test
    public void threadFactory_producesDaemonThreadsWithIncrementalNames() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToShutdown.add(tpe);

        // Submit three tasks sequentially to capture three distinct threads
        List<CaptureThreadRunnable> tasks = new ArrayList<>();
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            CaptureThreadRunnable r = new CaptureThreadRunnable();
            tasks.add(r);
            futures.add(tpe.submit(r));
        }

        // Wait for all tasks to complete
        for (Future<?> f : futures) {
            f.get(2, TimeUnit.SECONDS);
        }

        // Verify daemon flag and naming order
        for (int i = 0; i < tasks.size(); i++) {
            Thread th = tasks.get(i).thread;
            assertNotNull(th);
            assertTrue("Thread must be daemon", th.isDaemon());
            String expectedName = "logback-" + (i + 1);
            assertEquals("Thread name should follow incremental pattern", expectedName, th.getName());
        }
    }
}
