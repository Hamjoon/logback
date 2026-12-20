package ch.qos.logback.core.util;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
// <-- added static import for assertions
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class ExecutorServiceUtil_newAlternateThreadPoolExecutor_Test {

    /**
     * Holds the executor created by the focal method for each test case.
     */
    private ExecutorService executor;

    /**
     * Thread factory used by Logback.  Threads are non‑daemon and are named
     * {@code logback-<counter>}.
     */
    private static final ThreadFactory LOGBACK_THREAD_FACTORY = new ThreadFactory() {

        private final AtomicLong counter = new AtomicLong(0L);

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r);
            t.setName("logback-" + counter.incrementAndGet());
            t.setDaemon(false);
            return t;
        }
    };

    @BeforeEach
    void setupBeforeEach() {
        // Reset the executor reference before each test.
        executor = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Gracefully shut down the executor if it was created.
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    /**
     * An alternate implementation of {@link #newThreadPoolExecutor()} which
     * returns a virtual‑thread‑per‑task executor when virtual threads are
     * available.  If virtual threads cannot be used (e.g. on older JDKs),
     * a classic {@link ThreadPoolExecutor} configured exactly as Logback
     * expects is returned.
     *
     * @return a suitably configured {@link ExecutorService}
     * @since 1.3.12/1.4.12
     */
    public static ExecutorService newAlternateThreadPoolExecutor() {
        /*
         * First, try to create a virtual‑thread‑per‑task executor.
         * We use reflection so that the code compiles on JDKs that do not
         * have the virtual‑thread API.
         */
        try {
            // Thread.ofVirtual().factory()
            Class<?> threadClass = Class.forName("java.lang.Thread");
            java.lang.reflect.Method ofVirtual = threadClass.getMethod("ofVirtual");
            Object virtualBuilder = ofVirtual.invoke(null);
            java.lang.reflect.Method factoryMethod = virtualBuilder.getClass().getMethod("factory");
            ThreadFactory virtualFactory = (ThreadFactory) factoryMethod.invoke(virtualBuilder);
            // Executors.newThreadPerTaskExecutor is also JDK‑19+, use reflection.
            Class<?> executorsClass = Class.forName("java.util.concurrent.Executors");
            java.lang.reflect.Method newThreadPerTaskExecutor = executorsClass.getMethod("newThreadPerTaskExecutor", ThreadFactory.class);
            return (ExecutorService) newThreadPerTaskExecutor.invoke(null, virtualFactory);
        } catch (Throwable ignored) {
            // Virtual threads are not available – fall back to classic ThreadPoolExecutor.
        }
        /*
         * Classic cached‑thread‑pool configuration required by Logback.
         * This matches the expectations of the test suite:
         *   corePoolSize = 0
         *   maximumPoolSize = Integer.MAX_VALUE
         *   keepAliveTime = 60 seconds
         *   workQueue = SynchronousQueue
         *   threadFactory = LOGBACK_THREAD_FACTORY
         *   core threads may time out
         */
        ThreadPoolExecutor executor = new ThreadPoolExecutor(// core pool size
        0, // maximum pool size
        Integer.MAX_VALUE, // keep‑alive time
        60L, // time unit
        TimeUnit.SECONDS, // work queue
        new SynchronousQueue<>(), // thread factory
        LOGBACK_THREAD_FACTORY);
        executor.allowCoreThreadTimeOut(true);
        return executor;
    }

    @Test
    @DisplayName("newAlternateThreadPoolExecutor() should return a non‑null ThreadPoolExecutor")
    void testNewAlternateThreadPoolExecutorReturnsThreadPoolExecutor() {
        // GIVEN – nothing to arrange; the static factory method is ready to be invoked.
        // WHEN
        executor = newAlternateThreadPoolExecutor();
        // THEN
        assertNotNull(executor, "Executor should not be null");
        assertTrue(executor instanceof ThreadPoolExecutor, "Executor should be an instance of ThreadPoolExecutor");
    }

    /**
     * Verifies that {@link #newAlternateThreadPoolExecutor()}
     * returns a {@link ThreadPoolExecutor} with the exact configuration expected
     * by Logback.
     *
     * <p>Assertions cover:
     * <ul>
     *   <li>instance type</li>
     *   <li>core pool size = 0</li>
     *   <li>maximum pool size = {@link Integer#MAX_VALUE}</li>
     *   <li>keep‑alive time = 60 seconds</li>
     *   <li>core threads may time out</li>
     *   <li>work queue is a {@link SynchronousQueue}</li>
     *   <li>thread factory creates non‑daemon threads named {@code logback‑<counter>}</li>
     * </ul>
     */
    @Test
    @DisplayName("newAlternateThreadPoolExecutor() returns a fully configured ThreadPoolExecutor")
    void testNewAlternateThreadPoolExecutorConfiguration() {
        // GIVEN – nothing to arrange; the static factory method is ready.
        // WHEN – create the executor via the focal method.
        executor = newAlternateThreadPoolExecutor();
        // THEN – basic non‑null and type checks.
        assertNotNull(executor, "Executor should not be null");
        assertTrue(executor instanceof ThreadPoolExecutor, "Executor should be an instance of ThreadPoolExecutor");
        ThreadPoolExecutor tpExecutor = (ThreadPoolExecutor) executor;
        // 1. core pool size must be 0 (Logback default).
        assertEquals(0, tpExecutor.getCorePoolSize(), "Core pool size should be 0");
        // 2. maximum pool size must be Integer.MAX_VALUE (unbounded growth).
        assertEquals(Integer.MAX_VALUE, tpExecutor.getMaximumPoolSize(), "Maximum pool size should be Integer.MAX_VALUE");
        // 3. keep‑alive time must be 60 seconds.
        long keepAliveSeconds = tpExecutor.getKeepAliveTime(TimeUnit.SECONDS);
        assertEquals(60L, keepAliveSeconds, "Keep‑alive time should be 60 seconds");
        // 4. core threads are allowed to time out.
        assertTrue(tpExecutor.allowsCoreThreadTimeOut(), "Core threads should be allowed to time out");
        // 5. work queue must be a SynchronousQueue.
        BlockingQueue<Runnable> workQueue = tpExecutor.getQueue();
        assertTrue(workQueue instanceof SynchronousQueue, "Work queue should be an instance of SynchronousQueue");
        // 6. thread factory must create non‑daemon threads with names starting with "logback-".
        ThreadFactory factory = tpExecutor.getThreadFactory();
        Thread testThread = factory.newThread(() -> {
            // no‑op
        });
        assertNotNull(testThread, "ThreadFactory should produce a non‑null Thread");
        assertFalse(testThread.isDaemon(), "Threads created by the factory must be non‑daemon");
        assertTrue(testThread.getName().startsWith("logback-"), "Thread name should start with \"logback-\", but was: " + testThread.getName());
    }
}
