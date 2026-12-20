package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExecutorServiceUtilTest {

    /** Keep track of executors we create so they can be shut down after each test. */
    private final List<ExecutorService> executorsToClose = new ArrayList<>();

    @After
    public void tearDown() {
        for (ExecutorService es : executorsToClose) {
            if (es != null && !es.isShutdown()) {
                es.shutdownNow();
            }
        }
        executorsToClose.clear();
    }

    /** Helper that submits a runnable which records the thread that executed it. */
    private static class ThreadCapture implements Runnable {
        final CountDownLatch latch;
        volatile Thread thread;

        ThreadCapture(CountDownLatch latch) {
            this.latch = latch;
        }

        @Override
        public void run() {
            thread = Thread.currentThread();
            latch.countDown();
        }
    }

    /** -----------------------------------------------------------------------
     *  Test newScheduledExecutorService()
     *  -------------------------------------------------------------------- */
    @Test
    public void testNewScheduledExecutorService_propertiesAndThreadFactory() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        executorsToClose.add(ses);

        // Verify pool size matches constant
        assertEquals(CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE,
                ((ScheduledThreadPoolExecutor) ses).getCorePoolSize());

        // Submit a task and capture the thread used
        CountDownLatch latch = new CountDownLatch(1);
        ThreadCapture capture = new ThreadCapture(latch);
        ses.submit(capture);

        assertTrue("Task should complete promptly", latch.await(2, TimeUnit.SECONDS));
        Thread t = capture.thread;
        assertNotNull("Thread used by executor must not be null", t);

        // Verify daemon flag and naming convention
        assertTrue("Logback executor threads must be daemon", t.isDaemon());
        assertThat("Thread name must start with logback-", t.getName(),
                startsWith("logback-"));
        // The suffix after logback- should be an integer > 0
        String suffix = t.getName().substring("logback-".length());
        assertThat("Thread suffix must be numeric", suffix, matchesPattern("\\d+"));
        int num = Integer.parseInt(suffix);
        assertTrue("Thread number should be positive", num > 0);
    }

    /** -----------------------------------------------------------------------
     *  Test deprecated newExecutorService() – it should delegate to newThreadPoolExecutor()
     *  -------------------------------------------------------------------- */
    @Test
    public void testNewExecutorService_delegatesToThreadPoolExecutor() throws Exception {
        ExecutorService es = ExecutorServiceUtil.newExecutorService();
        executorsToClose.add(es);
        assertTrue(es instanceof ThreadPoolExecutor);

        ThreadPoolExecutor tpe = (ThreadPoolExecutor) es;
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // Verify thread factory behaviour (daemon + naming)
        CountDownLatch latch = new CountDownLatch(1);
        ThreadCapture capture = new ThreadCapture(latch);
        es.submit(capture);
        assertTrue(latch.await(2, TimeUnit.SECONDS));
        Thread thread = capture.thread;
        assertNotNull(thread);
        assertTrue(thread.isDaemon());
        assertThat(thread.getName(), startsWith("logback-"));
    }

    /** -----------------------------------------------------------------------
     *  Test newThreadPoolExecutor() – core/max sizes and SynchronousQueue usage
     *  -------------------------------------------------------------------- */
    @Test
    public void testNewThreadPoolExecutor_coreAndMaxPoolSize() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToClose.add(tpe);

        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // The work queue must be a SynchronousQueue
        assertTrue(tpe.getQueue() instanceof SynchronousQueue);

        // Submit two tasks to force creation of two threads (core pool size may be >0)
        CountDownLatch latch = new CountDownLatch(2);
        Runnable r = () -> {
            try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            latch.countDown();
        };
        tpe.submit(r);
        tpe.submit(r);
        assertTrue(latch.await(2, TimeUnit.SECONDS));

        // Verify that threads created by the pool obey the naming/daemon contract
        // We capture the thread names by submitting a task that records its thread.
        CountDownLatch nameLatch = new CountDownLatch(1);
        ThreadCapture capture = new ThreadCapture(nameLatch);
        tpe.submit(capture);
        assertTrue(nameLatch.await(2, TimeUnit.SECONDS));
        Thread thread = capture.thread;
        assertNotNull(thread);
        assertTrue(thread.isDaemon());
        assertThat(thread.getName(), startsWith("logback-"));
    }

    /** -----------------------------------------------------------------------
     *  Test shutdown(ExecutorService) – normal shutdown and null handling
     *  -------------------------------------------------------------------- */
    @Test
    public void testShutdown_normalAndNull() throws Exception {
        // Normal executor
        ExecutorService es = ExecutorServiceUtil.newThreadPoolExecutor();
        // Do NOT add to executorsToClose – we will shut it down ourselves
        es.submit(() -> {
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
        });
        ExecutorServiceUtil.shutdown(es);
        assertTrue("Executor should be shut down after shutdown()", es.isShutdown());

        // Shutdown again – should be idempotent and not throw
        ExecutorServiceUtil.shutdown(es);
        assertTrue(es.isShutdown());

        // Null argument must be ignored (no NPE)
        ExecutorServiceUtil.shutdown(null);
        // nothing to assert – just that no exception is thrown
    }

    /** -----------------------------------------------------------------------
     *  Test newAlternateThreadPoolExecutor() – currently delegates to newThreadPoolExecutor()
     *  -------------------------------------------------------------------- */
    @Test
    public void testNewAlternateThreadPoolExecutor_behaviour() throws Exception {
        ExecutorService alt = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        executorsToClose.add(alt);
        assertTrue(alt instanceof ThreadPoolExecutor);
        ThreadPoolExecutor tpe = (ThreadPoolExecutor) alt;

        // Verify same core / max pool sizes as the regular factory
        assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
        assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

        // Verify thread factory naming/daemon via a simple task
        CountDownLatch latch = new CountDownLatch(1);
        ThreadCapture capture = new ThreadCapture(latch);
        alt.submit(capture);
        assertTrue(latch.await(2, TimeUnit.SECONDS));
        Thread thread = capture.thread;
        assertNotNull(thread);
        assertTrue(thread.isDaemon());
        assertThat(thread.getName(), startsWith("logback-"));
    }

    /** -----------------------------------------------------------------------
     *  Additional robustness test: ensure that multiple executors share the same
     *  thread-number counter (names keep increasing globally).
     *  -------------------------------------------------------------------- */
    @Test
    public void testThreadFactory_globalCounterAcrossExecutors() throws Exception {
        // First executor – capture first thread number
        ExecutorService es1 = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToClose.add(es1);
        CountDownLatch latch1 = new CountDownLatch(1);
        ThreadCapture capture1 = new ThreadCapture(latch1);
        es1.submit(capture1);
        assertTrue(latch1.await(2, TimeUnit.SECONDS));
        int firstNumber = Integer.parseInt(capture1.thread.getName().replace("logback-", ""));

        // Second executor – capture next thread number
        ExecutorService es2 = ExecutorServiceUtil.newThreadPoolExecutor();
        executorsToClose.add(es2);
        CountDownLatch latch2 = new CountDownLatch(1);
        ThreadCapture capture2 = new ThreadCapture(latch2);
        es2.submit(capture2);
        assertTrue(latch2.await(2, TimeUnit.SECONDS));
        int secondNumber = Integer.parseInt(capture2.thread.getName().replace("logback-", ""));

        assertTrue("Thread numbers must increase across executors",
                secondNumber > firstNumber);
    }
}
