package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import java.lang.reflect.Method;

class ContextBase_stop_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ContextBase for each test to avoid cross‑test contamination.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the context is stopped so that any thread pools are cleaned up.
        if (context.isStarted()) {
            context.stop();
        }
    }

    /**
     * Helper that safely checks whether an {@link ExecutorService} has been shut down.
     * The executor may be {@code null} if it was never lazily created; in that case we
     * treat it as already shut down.
     */
    private static boolean isExecutorServiceShutdown(ExecutorService es) {
        return es == null || es.isShutdown();
    }

    /**
     * Helper that safely checks whether a {@link ScheduledExecutorService} has been shut down.
     */
    private static boolean isScheduledExecutorServiceShutdown(ScheduledExecutorService ses) {
        return ses == null || ses.isShutdown();
    }

    /**
     * Invokes the private {@code stopExecutorServices()} method via reflection.
     */
    private void invokeStopExecutorServices() throws Exception {
        Method m = ContextBase.class.getDeclaredMethod("stopExecutorServices");
        m.setAccessible(true);
        m.invoke(context);
    }

    /**
     * Verify that calling {@code stop()} on a brand‑new context (i.e. before {@code start()})
     * shuts down the executor services and leaves the context in the stopped state.
     */
    @Test
    void stopWithoutStart() {
        // WHEN
        context.stop();
        // THEN
        assertFalse(context.isStarted(), "Context should report not started after stop()");
        assertTrue(isExecutorServiceShutdown(context.getExecutorService()), "ExecutorService should be shut down after stop()");
        assertTrue(isScheduledExecutorServiceShutdown(context.getScheduledExecutorService()), "ScheduledExecutorService should be shut down after stop()");
    }

    /**
     * Verify that after a normal {@code start()}, calling {@code stop()} correctly
     * transitions the context to the stopped state and shuts down the executor services.
     */
    @Test
    void stopAfterStart() {
        // GIVEN
        context.start();
        assertTrue(context.isStarted(), "Pre‑condition: context must be started");
        // WHEN
        context.stop();
        // THEN
        assertFalse(context.isStarted(), "Context should report not started after stop()");
        assertTrue(isExecutorServiceShutdown(context.getExecutorService()), "ExecutorService should be shut down after stop()");
        assertTrue(isScheduledExecutorServiceShutdown(context.getScheduledExecutorService()), "ScheduledExecutorService should be shut down after stop()");
    }

    /**
     * Retrieves the private {@code scheduledFutures} list via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<ScheduledFuture<?>> getScheduledFuturesList() throws Exception {
        Field f = ContextBase.class.getDeclaredField("scheduledFutures");
        f.setAccessible(true);
        return (List<ScheduledFuture<?>>) f.get(context);
    }

    @Test
    void stopIdempotent() {
        // First stop (context never started)
        context.stop();
        assertFalse(context.isStarted());
        // Second stop – should remain false and not throw
        assertDoesNotThrow(() -> context.stop(), "Second stop() should not throw");
        assertFalse(context.isStarted(), "Started flag must stay false after second stop()");
    }

    @Test
    void executorServiceShutdownAfterStop() {
        // lazily creates executor services
        context.start();
        context.stop();
        assertTrue(isExecutorServiceShutdown(context.getExecutorService()), "ExecutorService must be shut down after stop()");
        assertTrue(isScheduledExecutorServiceShutdown(context.getScheduledExecutorService()), "ScheduledExecutorService must be shut down after stop()");
    }

    @Test
    void scheduledFuturesAreCancelledAndCleared() throws Exception {
        // Create a dummy task and schedule it
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {
        }, 1, TimeUnit.SECONDS);
        context.addScheduledFuture(future);
        // Verify the future is present before stop
        assertEquals(1, context.getCopyOfScheduledFutures().size(), "scheduledFutures should contain the scheduled task");
        // WHEN
        context.stop();
        // THEN
        assertTrue(future.isCancelled(), "ScheduledFuture must be cancelled after stop()");
        assertTrue(context.getCopyOfScheduledFutures().isEmpty(), "scheduledFutures list should be empty after stop()");
    }

    @Test
    void scheduledFuturesContainNullHandledGracefully() throws Exception {
        // Insert a null entry directly via reflection
        List<ScheduledFuture<?>> list = getScheduledFuturesList();
        list.add(null);
        // No exception should be thrown
        assertDoesNotThrow(() -> context.stop(), "stop() must handle null entries in scheduledFutures without NPE");
    }

    @Test
    void alreadyCancelledFutureRemainsCancelled() throws Exception {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {
        }, 1, TimeUnit.SECONDS);
        // Cancel it before adding to context
        future.cancel(true);
        assertTrue(future.isCancelled());
        context.addScheduledFuture(future);
        // stop() should not throw and future stays cancelled
        assertDoesNotThrow(() -> context.stop(), "stop() must handle already cancelled futures without error");
        assertTrue(future.isCancelled(), "Future should remain cancelled after stop()");
    }

    @Test
    void stopPropagatesExceptionFromFutureCancel() throws Exception {
        // Mock a ScheduledFuture whose cancel() throws RuntimeException
        ScheduledFuture<?> badFuture = mock(ScheduledFuture.class);
        doThrow(new RuntimeException("cancel failed")).when(badFuture).cancel(anyBoolean());
        // Add the mock to the internal list via reflection
        List<ScheduledFuture<?>> list = getScheduledFuturesList();
        list.add(badFuture);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> context.stop(), "RuntimeException from ScheduledFuture.cancel should propagate");
        assertEquals("cancel failed", ex.getMessage());
    }

    @Test
    void propertyMapRetainedAfterStop() {
        context.putProperty("key1", "value1");
        context.putProperty("key2", "value2");
        context.stop();
        assertEquals("value1", context.getProperty("key1"));
        assertEquals("value2", context.getProperty("key2"));
    }

    @Test
    void objectMapRetainedAfterStop() {
        Object obj1 = new Object();
        Object obj2 = new Object();
        context.putObject("obj1", obj1);
        context.putObject("obj2", obj2);
        context.stop();
        assertSame(obj1, context.getObject("obj1"));
        assertSame(obj2, context.getObject("obj2"));
    }

    @Test
    void canRestartAfterStop() {
        // First start‑stop cycle
        context.start();
        assertTrue(context.isStarted());
        context.stop();
        assertFalse(context.isStarted());
        // Second start should bring the context back to started state
        context.start();
        assertTrue(context.isStarted(), "Context should be started after second start()");
        // Executor services must be freshly created (not shut down)
        assertNotNull(context.getExecutorService(), "ExecutorService should be re‑initialized");
        assertFalse(isExecutorServiceShutdown(context.getExecutorService()), "ExecutorService must be active after restart");
        assertNotNull(context.getScheduledExecutorService(), "ScheduledExecutorService should be re‑initialized");
        assertFalse(isScheduledExecutorServiceShutdown(context.getScheduledExecutorService()), "ScheduledExecutorService must be active after restart");
    }

    @Test
    void concurrentStopInvocationsDoNotThrow() throws Exception {
        int threadCount = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        ConcurrentLinkedQueue<Throwable> errors = new ConcurrentLinkedQueue<>();
        // Ensure the context is started so that executor services exist
        context.start();
        for (int i = 0; i < threadCount; i++) {
            pool.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    context.stop();
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        doneLatch.await();
        pool.shutdownNow();
        // No thread should have thrown an exception
        assertTrue(errors.isEmpty(), "Concurrent stop() calls must not throw: " + errors);
        assertFalse(context.isStarted(), "Final started flag must be false");
        assertTrue(isExecutorServiceShutdown(context.getExecutorService()), "ExecutorService must be shut down after concurrent stops");
        assertTrue(isScheduledExecutorServiceShutdown(context.getScheduledExecutorService()), "ScheduledExecutorService must be shut down after concurrent stops");
    }

    @Test
    void privateStopExecutorServicesInvoked() throws Exception {
        // Schedule a task to obtain a future
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {
        }, 5, TimeUnit.SECONDS);
        context.addScheduledFuture(future);
        // Invoke the private method directly
        invokeStopExecutorServices();
        // Verify that the future was cancelled and the internal list cleared
        assertTrue(future.isCancelled(), "Future must be cancelled by stopExecutorServices()");
        assertTrue(context.getCopyOfScheduledFutures().isEmpty(), "scheduledFutures list should be empty after stopExecutorServices()");
    }
}
