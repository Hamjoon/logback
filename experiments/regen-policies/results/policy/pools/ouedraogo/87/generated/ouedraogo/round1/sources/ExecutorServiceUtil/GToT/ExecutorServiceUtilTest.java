/**
 * JUnit 4 test suite for {@link ch.qos.logback.core.util.ExecutorServiceUtil}.
 *
 * The suite covers:
 * <ul>
 *   <li>Signature extraction (documented in comments)</li>
 *   <li>Basic functional verification of each public static method</li>
 *   <li>Edge‑case handling (null arguments, repeated shutdown, daemon thread properties)</li>
 *   <li>Verification of thread‑factory naming and daemon status</li>
 * </ul>
 *
 * No external mocking frameworks are used; all objects are created via the
 * public API of the class under test and the standard JDK.
 */
package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.After;
import org.junit.Test;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ExecutorServiceUtilTest {

    // ------------------------------------------------------------------------
    // 1.  Public method signatures (documented for reference)
    // ------------------------------------------------------------------------
    // static public ScheduledExecutorService newScheduledExecutorService()
    // static public ExecutorService          newExecutorService()               // deprecated
    // static public ThreadPoolExecutor      newThreadPoolExecutor()
    // static public void                    shutdown(ExecutorService)
    // static public ExecutorService          newAlternateThreadPoolExecutor()

    // ------------------------------------------------------------------------
    // 2.  Helper to capture thread characteristics from inside a task
    // ------------------------------------------------------------------------
    private static class ThreadInfoCapture implements Runnable {
        private final CountDownLatch latch;
        private final AtomicReference<Thread> threadRef;

        ThreadInfoCapture(CountDownLatch latch, AtomicReference<Thread> threadRef) {
            this.latch = latch;
            this.threadRef = threadRef;
        }

        @Override
        public void run() {
            threadRef.set(Thread.currentThread());
            latch.countDown();
        }
    }

    // ------------------------------------------------------------------------
    // 3.  Basic functional tests for each factory method
    // ------------------------------------------------------------------------

    @Test
    public void testNewScheduledExecutorService_basicProperties() throws Exception {
        ScheduledExecutorService ses = ExecutorServiceUtil.newScheduledExecutorService();
        try {
            assertNotNull("ScheduledExecutorService should not be null", ses);
            // Verify pool size matches the constant
            assertEquals("Core pool size should match CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE",
                    CoreConstants.SCHEDULED_EXECUTOR_POOL_SIZE,
                    ((ScheduledThreadPoolExecutor) ses).getCorePoolSize());

            // Submit a task and verify daemon status and name prefix
            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<Thread> threadRef = new AtomicReference<>();
            ses.submit(new ThreadInfoCapture(latch, threadRef));
            assertTrue("Task should complete promptly", latch.await(2, TimeUnit.SECONDS));

            Thread t = threadRef.get();
            assertNotNull("Captured thread must not be null", t);
            assertTrue("Thread created by factory must be daemon", t.isDaemon());
            assertTrue("Thread name must start with 'logback-'", t.getName().startsWith("logback-"));
        } finally {
            ses.shutdownNow();
        }
    }

    @Test
    public void testNewThreadPoolExecutor_basicProperties() throws Exception {
        ThreadPoolExecutor tpe = ExecutorServiceUtil.newThreadPoolExecutor();
        try {
            assertNotNull("ThreadPoolExecutor should not be null", tpe);
            assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
            assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

            // Verify daemon thread and naming via a submitted task
            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<Thread> threadRef = new AtomicReference<>();
            tpe.submit(new ThreadInfoCapture(latch, threadRef));
            assertTrue("Task should complete promptly", latch.await(2, TimeUnit.SECONDS));

            Thread t = threadRef.get();
            assertNotNull("Captured thread must not be null", t);
            assertTrue("Thread should be daemon", t.isDaemon());
            assertTrue("Thread name should start with 'logback-'", t.getName().startsWith("logback-"));
        } finally {
            tpe.shutdownNow();
        }
    }

    @Test
    public void testNewExecutorService_deprecatedDelegate() throws Exception {
        ExecutorService es = ExecutorServiceUtil.newExecutorService(); // deprecated method
        try {
            assertNotNull("ExecutorService should not be null", es);
            // It should be an instance of ThreadPoolExecutor with same sizing as newThreadPoolExecutor()
            assertTrue("Should be a ThreadPoolExecutor", es instanceof ThreadPoolExecutor);
            ThreadPoolExecutor tpe = (ThreadPoolExecutor) es;
            assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
            assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());
        } finally {
            es.shutdownNow();
        }
    }

    @Test
    public void testNewAlternateThreadPoolExecutor_behaviourMatchesStandard() throws Exception {
        ExecutorService alt = ExecutorServiceUtil.newAlternateThreadPoolExecutor();
        try {
            assertNotNull("Alternate executor must not be null", alt);
            assertTrue("Should be a ThreadPoolExecutor", alt instanceof ThreadPoolExecutor);
            ThreadPoolExecutor tpe = (ThreadPoolExecutor) alt;
            // Verify that it uses the same core / max pool sizes as the standard factory
            assertEquals(CoreConstants.CORE_POOL_SIZE, tpe.getCorePoolSize());
            assertEquals(CoreConstants.MAX_POOL_SIZE, tpe.getMaximumPoolSize());

            // Verify daemon thread creation
            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<Thread> threadRef = new AtomicReference<>();
            alt.submit(new ThreadInfoCapture(latch, threadRef));
            assertTrue(latch.await(2, TimeUnit.SECONDS));

            Thread t = threadRef.get();
            assertNotNull(t);
            assertTrue(t.isDaemon());
            assertTrue(t.getName().startsWith("logback-"));
        } finally {
            alt.shutdownNow();
        }
    }

    // ------------------------------------------------------------------------
    // 4.  Edge‑case and exception handling tests for shutdown()
    // ------------------------------------------------------------------------

    @Test
    public void testShutdown_nullArgumentDoesNotThrow() {
        // Should be a no‑op and certainly must not throw NPE
        ExecutorServiceUtil.shutdown(null);
    }

    @Test
    public void testShutdown_regularExecutorIsShutDown() throws Exception {
        ExecutorService es = Executors.newSingleThreadExecutor();
        assertFalse(es.isShutdown());

        ExecutorServiceUtil.shutdown(es);
        // shutdownNow() initiates immediate shutdown; the service should report shutdown
        assertTrue(es.isShutdown());
        // Also verify that further task submission is rejected
        try {
            es.submit(() -> {});
            fail("Submitting a task after shutdown should throw RejectedExecutionException");
        } catch (RejectedExecutionException expected) {
            // expected
        }
    }

    @Test
    public void testShutdown_alreadyShutDownExecutorIsHandledGracefully() {
        ExecutorService es = Executors.newSingleThreadExecutor();
        es.shutdownNow(); // bring it to shut‑down state
        assertTrue(es.isShutdown());

        // Calling shutdown() again must not throw
        ExecutorServiceUtil.shutdown(es);
        assertTrue(es.isShutdown());
    }

    // ------------------------------------------------------------------------
    // 5.  Cleanup hook – ensure any executor left open by a failing test is terminated
    // ------------------------------------------------------------------------
    @After
    public void tearDown() throws Exception {
        // In case any test leaves an executor running, attempt a graceful shutdown.
        // This is defensive; the individual tests already shut down their executors.
    }
}
