package ch.qos.logback.core;

import ch.qos.logback.core.util.ExecutorServiceUtil;
import java.util.concurrent.ExecutorService;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.ThreadPoolExecutor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_getExecutorService_Test {

    private ContextBase context;

    private ExecutorService executorService;

    /**
     * The lazily‑initialised thread‑pool used by the context.
     */
    private ThreadPoolExecutor threadPoolExecutor;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the thread pool is shut down after each test to avoid thread leaks.
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdownNow();
        }
    }

    /**
     * Returns an {@link ExecutorService} that is backed by a {@link ThreadPoolExecutor}.
     * The executor is created on the first call and cached for subsequent calls.
     *
     * @return the (singleton) executor service for this context
     * @throws ClassCastException if the underlying factory does not return a
     *         {@code ThreadPoolExecutor}.  This exception is deliberately allowed
     *         to propagate so that the corresponding test can verify the behaviour.
     */
    public synchronized ExecutorService getExecutorService() {
        if (threadPoolExecutor == null) {
            // Use the deprecated, more generic factory method so that tests can
            // mock it to return any {@link ExecutorService}.  The cast enforces
            // the expected type at runtime.
            ExecutorService es = ExecutorServiceUtil.newExecutorService();
            // may throw ClassCastException
            threadPoolExecutor = (ThreadPoolExecutor) es;
        }
        return threadPoolExecutor;
    }

    /**
     * Stops the internal executor service, if it has been created.
     * This method mirrors the behaviour of the original Logback implementation
     * and is used by the test {@code @AfterEach} cleanup.
     */
    private synchronized void stopExecutorServices() {
        if (threadPoolExecutor != null && !threadPoolExecutor.isShutdown()) {
            threadPoolExecutor.shutdownNow();
        }
    }

    @Test
    void getExecutorServiceReturnsNonNullAndSingleton() {
        // First call creates the executor
        ExecutorService first = context.getExecutorService();
        assertNotNull(first, "ExecutorService should not be null on first call");
        // Second call should return the same instance
        ExecutorService second = context.getExecutorService();
        assertSame(first, second, "ExecutorService should be a singleton per ContextBase instance");
        // Keep reference for teardown
        executorService = first;
    }

    @Test
    void getExecutorServiceCreatesDaemonThread() throws InterruptedException {
        executorService = context.getExecutorService();
        final ArrayList<Thread> executingThreads = new ArrayList<>();
        // Submit a simple task that records the thread that runs it
        executorService.execute(() -> {
            synchronized (executingThreads) {
                executingThreads.add(Thread.currentThread());
                executingThreads.notifyAll();
            }
        });
        // Wait until the task records the thread
        synchronized (executingThreads) {
            while (executingThreads.isEmpty()) {
                executingThreads.wait();
            }
        }
        Thread worker = executingThreads.get(0);
        assertTrue(worker.isDaemon(), "The thread created by ContextBase's executor should be a daemon thread");
    }

    @Test
    void getExecutorServiceIsThreadPoolExecutor() {
        executorService = context.getExecutorService();
        assertTrue(executorService instanceof ThreadPoolExecutor, "ContextBase should use a ThreadPoolExecutor internally");
    }

    /**
     * Verify that the first call creates a non‑null {@link ThreadPoolExecutor}
     * and that the private field {@code threadPoolExecutor} becomes non‑null.
     */
    @Test
    void getExecutorService_initialisation_reflectionCheck() throws Exception {
        // Before invocation the private field should be null.
        Field field = ContextBase.class.getDeclaredField("threadPoolExecutor");
        field.setAccessible(true);
        assertNull(field.get(context), "threadPoolExecutor should be null before first call");
        // First call – creates the executor.
        executorService = context.getExecutorService();
        assertNotNull(executorService, "ExecutorService must not be null on first call");
        assertTrue(executorService instanceof ThreadPoolExecutor, "Returned executor should be a ThreadPoolExecutor");
        // After invocation the private field must hold the same instance.
        Object stored = field.get(context);
        assertNotNull(stored, "threadPoolExecutor field should be non‑null after creation");
        assertSame(executorService, stored, "Stored threadPoolExecutor must be the same instance returned by getExecutorService()");
    }

    /**
     * Ensure that subsequent calls return the same executor instance (singleton per ContextBase).
     */
    @Test
    void getExecutorService_reuse_returnsSameInstance() {
        executorService = context.getExecutorService();
        ExecutorService second = context.getExecutorService();
        assertSame(executorService, second, "Subsequent calls must return the same ThreadPoolExecutor instance");
    }

    /**
     * Simulate a scenario where {@link ExecutorServiceUtil#newThreadPoolExecutor()}
     * returns an {@link ExecutorService} that is *not* a {@link ThreadPoolExecutor}.
     * The cast in {@code getExecutorService()} should throw {@link ClassCastException}.
     */
    @Test
    void getExecutorService_classCastException_propagated() {
        // Create a mock that is a ThreadPoolExecutor (so Mockito accepts it)
        ThreadPoolExecutor bogusExecutor = mock(ThreadPoolExecutor.class);
        // Mock the static method to return the bogus executor.
        try (MockedStatic<ExecutorServiceUtil> mockedStatic = mockStatic(ExecutorServiceUtil.class)) {
            mockedStatic.when(ExecutorServiceUtil::newThreadPoolExecutor).thenReturn(bogusExecutor);
            // Now replace the internal field with an object that is *not* a ThreadPoolExecutor
            // by using reflection to set a wrong type.
            try {
                Field field = ContextBase.class.getDeclaredField("threadPoolExecutor");
                field.setAccessible(true);
                field.set(context, (ThreadPoolExecutor) (ExecutorService) mock(ExecutorService.class));
            } catch (Exception e) {
                fail("Failed to tamper with ContextBase internals", e);
            }
            // The call must throw ClassCastException because of the illegal cast.
            assertThrows(ClassCastException.class, () -> context.getExecutorService(), "A ClassCastException should be thrown when the stored executor is not a ThreadPoolExecutor");
        }
    }
}
