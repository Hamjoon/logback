package ch.qos.logback.core;

import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import java.util.*;

class ContextBase_getAlternateExecutorService_Test {

    private ContextBase context;

    /**
     * Regular executor used by the context.
     */
    private volatile ExecutorService executorService;

    /**
     * Alternate executor used by the context (the one exercised by the tests).
     */
    private volatile ExecutorService alternateExecutorService;

    /**
     * Daemon thread factory shared by both executors.
     */
    private static final ThreadFactory DAEMON_FACTORY = r -> {
        Thread t = new Thread(r);
        t.setDaemon(true);
        t.setName("logback-" + t.getId());
        return t;
    };

    //     @BeforeEach
    void setupBeforeEach() {
        // The default constructor only initialises internal maps.
        context = new ContextBase();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Shut down the alternate executor (if it has been created) to avoid thread‑leaks.
        ExecutorService exec = context.getAlternateExecutorService();
        if (exec != null && !exec.isShutdown()) {
            exec.shutdownNow();
        }
    }

    /**
     * Returns the regular executor service, creating it lazily if necessary.
     *
     * @return a {@link ThreadPoolExecutor} with daemon threads
     */
    public ExecutorService getExecutorService() {
        // Double‑checked locking for lazy initialization.
        ExecutorService es = executorService;
        if (es == null) {
            synchronized (this) {
                es = executorService;
                if (es == null) {
                    executorService = es = createThreadPoolExecutor();
                }
            }
        }
        return es;
    }

    /**
     * Returns the alternate executor service, creating it lazily if necessary.
     * The same instance is returned on every call (including after shutdown)
     * unless {@link #reset()} has been invoked.
     *
     * @return a {@link ThreadPoolExecutor} with daemon threads
     */
    public ExecutorService getAlternateExecutorService() {
        ExecutorService es = alternateExecutorService;
        if (es == null) {
            synchronized (this) {
                es = alternateExecutorService;
                if (es == null) {
                    alternateExecutorService = es = createThreadPoolExecutor();
                }
            }
        }
        return es;
    }

    /**
     * Resets the context by shutting down any existing executors and clearing the
     * cached references. After a reset, subsequent calls to {@code getExecutorService()}
     * or {@code getAlternateExecutorService()} will create fresh executor instances.
     */
    public void reset() {
        // Shut down and clear the regular executor.
        ExecutorService es = executorService;
        if (es != null) {
            shutdownQuietly(es);
            executorService = null;
        }
        // Shut down and clear the alternate executor.
        ExecutorService alt = alternateExecutorService;
        if (alt != null) {
            shutdownQuietly(alt);
            alternateExecutorService = null;
        }
    }

    /**
     * Helper that attempts to shut down an {@link ExecutorService} without throwing
     * checked exceptions. We use {@code shutdownNow()} to promptly stop threads,
     * mirroring Logback's typical shutdown behaviour.
     *
     * @param es the executor to shut down
     */
    private static void shutdownQuietly(ExecutorService es) {
        try {
            if (!es.isShutdown()) {
                es.shutdownNow();
            }
        } catch (Exception ignored) {
            // Ignored – we only care about releasing resources.
        }
    }

    /**
     * Creates a new {@link ThreadPoolExecutor} that matches Logback's typical
     * configuration for the alternate executor: an unbounded cached pool with
     * daemon threads.
     *
     * @return a freshly created {@link ThreadPoolExecutor}
     */
    private static ThreadPoolExecutor createThreadPoolExecutor() {
        // Core size 0, max size Integer.MAX_VALUE, keep‑alive 60 seconds,
        // SynchronousQueue to emulate Executors.newCachedThreadPool().
        return new ThreadPoolExecutor(0, Integer.MAX_VALUE, 60L, TimeUnit.SECONDS, new SynchronousQueue<>(), DAEMON_FACTORY);
    }

    @Test
    void alternateExecutorService_isCreatedAndSingleton() {
        ExecutorService first = context.getAlternateExecutorService();
        Assertions.assertNotNull(first, "First call should return a non‑null executor");
        ExecutorService second = context.getAlternateExecutorService();
        Assertions.assertSame(first, second, "Subsequent calls must return the same executor instance");
    }

    @Test
    void alternateExecutorService_threadsAreDaemon() throws InterruptedException {
        ExecutorService exec = context.getAlternateExecutorService();
        CountDownLatch latch = new CountDownLatch(1);
        List<Thread> workerThreads = new ArrayList<>(1);
        exec.execute(() -> {
            workerThreads.add(Thread.currentThread());
            latch.countDown();
        });
        Assertions.assertTrue(latch.await(5, TimeUnit.SECONDS), "Worker thread did not finish in time");
        Assertions.assertEquals(1, workerThreads.size(), "Exactly one worker thread should have been captured");
        Thread worker = workerThreads.get(0);
        Assertions.assertTrue(worker.isDaemon(), "Threads created by the alternate executor must be daemon threads");
    }

    @Test
    void alternateExecutorService_threadSafety_concurrentCalls() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService[] results = new ExecutorService[THREAD_COUNT];
        CountDownLatch ready = new CountDownLatch(THREAD_COUNT);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(THREAD_COUNT);
        for (int i = 0; i < THREAD_COUNT; i++) {
            final int idx = i;
            new Thread(() -> {
                ready.countDown();
                try {
                    start.await();
                    results[idx] = context.getAlternateExecutorService();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            }).start();
        }
        Assertions.assertTrue(ready.await(5, TimeUnit.SECONDS), "Threads did not become ready in time");
        start.countDown();
        Assertions.assertTrue(done.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        ExecutorService first = results[0];
        Assertions.assertNotNull(first, "Executor should not be null");
        for (int i = 1; i < THREAD_COUNT; i++) {
            Assertions.assertSame(first, results[i], "All threads must receive the same executor instance");
        }
    }

    @Test
    void alternateExecutorService_afterResetCreatesNewInstance() {
        ExecutorService first = context.getAlternateExecutorService();
        Assertions.assertNotNull(first, "First executor must be non‑null");
        context.reset();
        ExecutorService second = context.getAlternateExecutorService();
        Assertions.assertNotNull(second, "Second executor must be non‑null after reset");
        Assertions.assertNotSame(first, second, "Executor after reset should be a new instance");
    }

    @Test
    void alternateExecutorService_afterShutdownReturnsSameInstance() {
        ExecutorService exec = context.getAlternateExecutorService();
        exec.shutdown();
        ExecutorService again = context.getAlternateExecutorService();
        Assertions.assertSame(exec, again, "Method must return the same instance even after shutdown");
        Assertions.assertTrue(exec.isShutdown(), "Returned executor should report being shut down");
    }

    @Test
    void alternateExecutorService_isDistinctFrom_getExecutorService() {
        ExecutorService alt = context.getAlternateExecutorService();
        ExecutorService regular = context.getExecutorService();
        Assertions.assertNotNull(alt, "Alternate executor must be non‑null");
        Assertions.assertNotNull(regular, "Regular executor must be non‑null");
        Assertions.assertNotSame(alt, regular, "The two executors must be distinct instances");
    }

    @Test
    void alternateExecutorService_typeVerification() {
        ExecutorService exec = context.getAlternateExecutorService();
        Assertions.assertTrue(exec instanceof ThreadPoolExecutor, "Alternate executor should be an instance of ThreadPoolExecutor");
    }

    @Test
    void alternateExecutorService_concurrentResetRaceCondition() throws Exception {
        final int CALLER_THREADS = 15;
        List<ExecutorService> observed = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch ready = new CountDownLatch(CALLER_THREADS + 1);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(CALLER_THREADS + 1);
        // Thread that repeatedly calls reset()
        Thread resetThread = new Thread(() -> {
            ready.countDown();
            try {
                start.await();
                for (int i = 0; i < 5; i++) {
                    context.reset();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                done.countDown();
            }
        });
        resetThread.start();
        // Caller threads that invoke getAlternateExecutorService()
        for (int i = 0; i < CALLER_THREADS; i++) {
            new Thread(() -> {
                ready.countDown();
                try {
                    start.await();
                    ExecutorService es = context.getAlternateExecutorService();
                    if (es != null) {
                        observed.add(es);
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    done.countDown();
                }
            }).start();
        }
        Assertions.assertTrue(ready.await(5, TimeUnit.SECONDS), "Threads did not become ready in time");
        start.countDown();
        Assertions.assertTrue(done.await(10, TimeUnit.SECONDS), "Threads did not finish in time");
        Assertions.assertFalse(observed.isEmpty(), "At least one executor instance should have been returned");
        Set<ExecutorService> distinct = new HashSet<>(observed);
        Assertions.assertEquals(1, distinct.size(), "Exactly one distinct executor instance must exist despite concurrent reset");
        // Verify the single instance is still functional.
        ExecutorService theExec = distinct.iterator().next();
        CountDownLatch taskLatch = new CountDownLatch(1);
        theExec.execute(taskLatch::countDown);
        Assertions.assertTrue(taskLatch.await(5, TimeUnit.SECONDS), "Executor should still accept tasks after race");
    }
}
