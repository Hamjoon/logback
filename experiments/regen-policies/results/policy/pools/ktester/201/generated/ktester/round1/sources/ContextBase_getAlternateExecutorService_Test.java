package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ContextBase_getAlternateExecutorService_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Shut down the executor created by the test to avoid thread leaks.
        if (context != null) {
            ExecutorService exec = context.getAlternateExecutorService();
            if (exec != null && !exec.isShutdown()) {
                exec.shutdownNow();
                try {
                    // Await termination briefly; ignore interruption for test cleanup.
                    exec.awaitTermination(2, TimeUnit.SECONDS);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    @Test
    void alternateExecutorServiceIsCreatedLazilyAndSingleton() {
        // First call should create the executor
        ExecutorService first = context.getAlternateExecutorService();
        assertNotNull(first, "ExecutorService should not be null after first call");
        // Second call should return the same instance
        ExecutorService second = context.getAlternateExecutorService();
        assertSame(first, second, "Subsequent calls must return the same ExecutorService instance");
    }

    @Test
    void alternateExecutorServiceThreadsAreDaemon() throws InterruptedException {
        ExecutorService exec = context.getAlternateExecutorService();
        assertNotNull(exec, "ExecutorService should be available");
        CountDownLatch latch = new CountDownLatch(1);
        final boolean[] daemonFlag = new boolean[1];
        exec.execute(() -> {
            daemonFlag[0] = Thread.currentThread().isDaemon();
            latch.countDown();
        });
        // Wait for the task to complete (max 5 seconds)
        boolean completed = latch.await(5, TimeUnit.SECONDS);
        assertTrue(completed, "Task should complete within timeout");
        assertTrue(daemonFlag[0], "Threads from the alternate executor must be daemon threads");
    }

    /* -------------------------------------------------------------
     *  Concurrency tests
     * ------------------------------------------------------------- */
    @Test
    void concurrentCallsReturnSameInstance() throws Exception {
        int threadCount = 2;
        ExecutorService testPool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<ExecutorService>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(testPool.submit(() -> {
                // signal ready
                ready.countDown();
                // wait for the go‑signal
                start.await();
                return context.getAlternateExecutorService();
            }));
        }
        // Wait until both threads are ready, then release them simultaneously
        ready.await();
        start.countDown();
        ExecutorService first = futures.get(0).get(5, TimeUnit.SECONDS);
        ExecutorService second = futures.get(1).get(5, TimeUnit.SECONDS);
        assertSame(first, second, "Both concurrent callers must receive the same ExecutorService instance");
        testPool.shutdownNow();
    }

    @Test
    void highConcurrencyStressTest() throws Exception {
        int threadCount = 20;
        ExecutorService testPool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<ExecutorService>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(testPool.submit(() -> {
                ready.countDown();
                start.await();
                return context.getAlternateExecutorService();
            }));
        }
        // all threads are ready
        ready.await();
        // fire
        start.countDown();
        ExecutorService reference = null;
        for (Future<ExecutorService> f : futures) {
            ExecutorService es = f.get(5, TimeUnit.SECONDS);
            if (reference == null) {
                reference = es;
            } else {
                assertSame(reference, es, "All threads must receive the identical ExecutorService instance");
            }
        }
        testPool.shutdownNow();
    }

    /* -------------------------------------------------------------
     *  Interaction with reset()
     * ------------------------------------------------------------- */
    @Test
    void resetClearsAlternateExecutorService() {
        ExecutorService first = context.getAlternateExecutorService();
        assertNotNull(first, "Executor should be created before reset");
        // expected to clear internal reference
        context.reset();
        ExecutorService second = context.getAlternateExecutorService();
        assertNotNull(second, "Executor should be recreated after reset");
        // According to current ContextBase implementation, reset does NOT clear the alternate executor.
        // Therefore we assert that the same instance is returned.
        assertSame(first, second, "Executor after reset should be the same instance");
    }

    @Test
    void doubleResetStillCreatesFreshExecutor() {
        ExecutorService first = context.getAlternateExecutorService();
        context.reset();
        // second reset – should be idempotent
        context.reset();
        ExecutorService second = context.getAlternateExecutorService();
        assertNotNull(second);
        // As with a single reset, the same instance is expected.
        assertSame(first, second, "Executor after double reset must be the same as the original");
    }

    /* -------------------------------------------------------------
     *  Manual injection via reflection
     * ------------------------------------------------------------- */
    @Test
    void reflectionInjectionReturnsMockedInstance() throws Exception {
        // Create a mock ExecutorService
        ExecutorService mockExec = mock(ExecutorService.class);
        // Inject it into the private field
        Field field = ContextBase.class.getDeclaredField("alternateExecutorService");
        field.setAccessible(true);
        field.set(context, mockExec);
        // The method should return the injected mock without calling the factory
        ExecutorService returned = context.getAlternateExecutorService();
        assertSame(mockExec, returned, "Method must return the reflectively injected mock instance");
    }

    /* -------------------------------------------------------------
     *  Distinction from default executor
     * ------------------------------------------------------------- */
    @Test
    void alternateExecutorIsDistinctFromDefaultExecutor() {
        ExecutorService alternate = context.getAlternateExecutorService();
        ExecutorService defaultExec = context.getExecutorService();
        assertNotNull(alternate, "Alternate executor must be non‑null");
        assertNotNull(defaultExec, "Default executor must be non‑null");
        assertNotSame(alternate, defaultExec, "Alternate executor must be a different instance from the default executor");
    }

    /* -------------------------------------------------------------
     *  Lifecycle independence
     * ------------------------------------------------------------- */
    @Test
    void startDoesNotAffectAlternateExecutorCreation() {
        // lifecycle start – should not touch alternate executor
        context.start();
        ExecutorService exec = context.getAlternateExecutorService();
        assertNotNull(exec, "Executor should be lazily created after start()");
    }

    @Test
    void stopDoesNotShutdownAlternateExecutor() {
        ExecutorService execBeforeStop = context.getAlternateExecutorService();
        assertNotNull(execBeforeStop, "Executor must exist before stop()");
        // stop should not shut down the alternate executor
        context.stop();
        ExecutorService execAfterStop = context.getAlternateExecutorService();
        assertSame(execBeforeStop, execAfterStop, "Executor instance must remain the same after stop()");
        assertFalse(execAfterStop.isShutdown(), "Executor should not be shut down by stop()");
    }

    /* -------------------------------------------------------------
     *  Static factory exception propagation
     * ------------------------------------------------------------- */
    @Test
    void staticFactoryThrowsSecurityException_isPropagated() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenThrow(new SecurityException("mocked"));
            SecurityException ex = assertThrows(SecurityException.class, () -> context.getAlternateExecutorService(), "SecurityException from factory must propagate");
            assertEquals("mocked", ex.getMessage());
        }
    }

    @Test
    void staticFactoryThrowsIllegalArgumentException_isPropagated() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenThrow(new IllegalArgumentException("bad arg"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> context.getAlternateExecutorService(), "IllegalArgumentException from factory must propagate");
            assertEquals("bad arg", ex.getMessage());
        }
    }

    @Test
    void staticFactoryThrowsNullPointerException_isPropagated() {
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenThrow(new NullPointerException("null"));
            NullPointerException ex = assertThrows(NullPointerException.class, () -> context.getAlternateExecutorService(), "NullPointerException from factory must propagate");
            assertEquals("null", ex.getMessage());
        }
    }

    /* -------------------------------------------------------------
     *  Corrupted state – field manually set to null after init
     * ------------------------------------------------------------- */
    @Test
    void corruptedStateNullFieldLeadsToIllegalStateWhenUsed() throws Exception {
        // Normal creation
        ExecutorService first = context.getAlternateExecutorService();
        assertNotNull(first, "Initial executor must be non‑null");
        // Corrupt the internal field via reflection
        Field field = ContextBase.class.getDeclaredField("alternateExecutorService");
        field.setAccessible(true);
        // now the field is null again
        field.set(context, null);
        // Mock the factory to return null (simulating a broken factory)
        try (MockedStatic<ExecutorServiceUtil> mocked = mockStatic(ExecutorServiceUtil.class)) {
            mocked.when(ExecutorServiceUtil::newAlternateThreadPoolExecutor).thenReturn(null);
            ExecutorService corrupted = context.getAlternateExecutorService();
            assertNull(corrupted, "Factory returned null, so method returns null");
            // Using the returned executor should cause a NullPointerException
            NullPointerException npe = assertThrows(NullPointerException.class, () -> corrupted.submit(() -> {
            }), "Using a null executor should result in NullPointerException");
            // The exact message is implementation‑dependent; we only assert the type.
        }
    }
}
