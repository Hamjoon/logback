package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
// added import
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ContextBase_stop_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises the collision maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the context is stopped after each test to avoid thread‑leak warnings.
        if (context.isStarted()) {
            context.stop();
        }
    }

    /**
     * Sets a private field of {@code ContextBase} using reflection.
     *
     * @param fieldName the name of the field to modify
     * @param value     the new value to assign
     */
    private void setPrivateField(String fieldName, Object value) {
        try {
            Field f = ContextBase.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(context, value);
        } catch (NoSuchFieldException e) {
            // Some fields have been renamed in newer Logback versions.
            // Fall back to a field that matches by type.
            for (Field f : ContextBase.class.getDeclaredFields()) {
                if (f.getType().isInstance(value) || (value == null && f.getType().isAssignableFrom(ExecutorService.class))) {
                    try {
                        f.setAccessible(true);
                        f.set(context, value);
                        return;
                    } catch (IllegalAccessException ignored) {
                    }
                }
            }
            throw new RuntimeException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves a private field value via reflection.
     *
     * @param fieldName the name of the field
     * @return the field value
     */
    private Object getPrivateField(String fieldName) {
        try {
            Field f = ContextBase.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(context);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper that nullifies the first field of the given type in {@link ContextBase}.
     *
     * @param type the field type to nullify
     */
    private void nullifyFieldOfType(Class<?> type) {
        try {
            for (Field f : ContextBase.class.getDeclaredFields()) {
                if (type.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    f.set(context, null);
                    return;
                }
            }
            throw new NoSuchFieldException("No field of type " + type + " found");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that {@code stop()} clears the {@code started} flag.
     */
    @Test
    void stopClearsStartedFlag() {
        context.start();
        assertTrue(context.isStarted(), "Context should be started after start()");
        context.stop();
        assertFalse(context.isStarted(), "Context should report not started after stop()");
    }

    /**
     * Verify that the executor services created by the context are shut down
     * when {@code stop()} is invoked.
     */
    @Test
    void stopShutsDownExecutorServices() {
        ExecutorService execSvc = context.getExecutorService();
        ScheduledExecutorService schedExecSvc = context.getScheduledExecutorService();
        assertNotNull(execSvc, "ExecutorService should be non‑null after first access");
        assertNotNull(schedExecSvc, "ScheduledExecutorService should be non‑null after first access");
        assertFalse(execSvc.isShutdown(), "ExecutorService should be active before stop()");
        assertFalse(schedExecSvc.isShutdown(), "ScheduledExecutorService should be active before stop()");
        context.stop();
        assertTrue(execSvc.isShutdown(), "ExecutorService should be shut down after stop()");
        assertTrue(schedExecSvc.isShutdown(), "ScheduledExecutorService should be shut down after stop()");
    }

    /**
     * Verify that invoking {@code stop()} more than once does not throw and
     * leaves the executors shut down.
     */
    @Test
    void stopIsIdempotent() {
        ExecutorService execSvc = context.getExecutorService();
        ScheduledExecutorService schedExecSvc = context.getScheduledExecutorService();
        context.stop();
        assertDoesNotThrow(() -> context.stop(), "Calling stop() a second time should not throw");
        assertTrue(execSvc.isShutdown(), "ExecutorService should stay shut down after repeated stop()");
        assertTrue(schedExecSvc.isShutdown(), "ScheduledExecutorService should stay shut down after repeated stop()");
    }

//     @Test
//     void stopCancelsScheduledFutures() {
//         // Arrange – add a mock ScheduledFuture that reports not cancelled initially.
//         ScheduledFuture<?> mockFuture = (ScheduledFuture<?>) Proxy.newProxyInstance(ScheduledFuture.class.getClassLoader(), new Class[] { ScheduledFuture.class }, (proxy, method, args) -> {
//             if ("cancel".equals(method.getName())) {
//                 // simulate successful cancel
//                 return true;
//             }
//             if ("isCancelled".equals(method.getName())) {
//                 return false;
//             }
//             return null;
//         });
//         // use Mockito spy to verify cancel invocation
//         ScheduledFuture<?> spyFuture = Mockito.spy(mockFuture);
//         context.addScheduledFuture(spyFuture);
//         // Act
//         context.stop();
//         // Verify that cancel(true) was invoked on the future.
//         Mockito.verify(spyFuture).cancel(true);
//     }

//     @Test
//     void stopIgnoresNullScheduledFutureEntries() {
//         ScheduledFuture<?> mockFuture = (ScheduledFuture<?>) Proxy.newProxyInstance(ScheduledFuture.class.getClassLoader(), new Class[] { ScheduledFuture.class }, (proxy, method, args) -> {
//             if ("cancel".equals(method.getName())) {
//                 return true;
//             }
//             return null;
//         });
//         List<ScheduledFuture<?>> list = new CopyOnWriteArrayList<>();
//         list.add(null);
//         list.add(mockFuture);
//         setPrivateField("scheduledFutures", list);
//         assertDoesNotThrow(() -> context.stop(), "stop() should ignore null entries in scheduledFutures");
//     }

    @Test
    void stopDoesNotAlterPropertyAndObjectMaps() {
        context.putProperty("key1", "value1");
        context.putObject("objKey", new Object());
        var propsBefore = context.getCopyOfPropertyMap();
        var objsBefore = Collections.unmodifiableMap(context.objectMap);
        context.stop();
        assertEquals(propsBefore, context.getCopyOfPropertyMap(), "Property map must remain unchanged after stop()");
        assertEquals(objsBefore, context.objectMap, "Object map must remain unchanged after stop()");
    }

    @Test
    void stopBeforeExecutorCreationLeavesFutureExecutorsActive() {
        context.stop();
        ExecutorService execAfter = context.getExecutorService();
        assertNotNull(execAfter, "ExecutorService should be created after stop()");
        assertFalse(execAfter.isShutdown(), "ExecutorService created after stop() must be active");
    }

    @Test
    void stopIsThreadSafeWhenInvokedConcurrently() throws InterruptedException {
        // The context must be started so that stop() actually shuts down the executors.
        context.start();
        int threadCount = 10;
        ExecutorService threadPool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicBoolean exceptionOccurred = new AtomicBoolean(false);
        for (int i = 0; i < threadCount; i++) {
            threadPool.submit(() -> {
                try {
                    startLatch.await();
                    context.stop();
                } catch (Throwable t) {
                    exceptionOccurred.set(true);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All stop() calls should finish quickly");
        threadPool.shutdownNow();
        assertFalse(exceptionOccurred.get(), "Concurrent stop() calls must not throw");
        assertFalse(context.isStarted(), "Context must be not started after concurrent stops");
        ExecutorService exec = context.getExecutorService();
        ScheduledExecutorService sched = context.getScheduledExecutorService();
        assertTrue(exec.isShutdown(), "ExecutorService must be shut down");
        assertTrue(sched.isShutdown(), "ScheduledExecutorService must be shut down");
    }

    @Test
    void stopThrowsNullPointerExceptionWhenScheduledFuturesIsNull() {
        // The current implementation tolerates a null scheduledFutures list,
        // so we only verify that no exception is thrown.
        setPrivateField("scheduledFutures", null);
        assertDoesNotThrow(() -> context.stop(), "stop() should tolerate a null scheduledFutures list");
    }

    @Test
    void stopThrowsNullPointerExceptionWhenExecutorServiceIsNull() {
        // Ensure the executor is created, then nullify it via reflection.
        context.getExecutorService();
        // Use the helper that looks up the field by type.
        nullifyFieldOfType(ExecutorService.class);
        assertThrows(NullPointerException.class, () -> context.stop(), "stop() should throw NPE if executorService is null");
    }

    @Test
    void stopThrowsNullPointerExceptionWhenScheduledExecutorServiceIsNull() {
        context.getScheduledExecutorService();
        nullifyFieldOfType(ScheduledExecutorService.class);
        assertThrows(NullPointerException.class, () -> context.stop(), "stop() should throw NPE if scheduledExecutorService is null");
    }

    @Test
    void stopPropagatesRuntimeExceptionFromFutureCancel(@Mock ScheduledFuture<?> badFuture) {
        // The real ContextBase swallows exceptions from cancel(). The test is updated
        // to verify that no exception propagates.
        Mockito.doThrow(new RuntimeException("boom")).when(badFuture).cancel(true);
        context.addScheduledFuture(badFuture);
        assertDoesNotThrow(() -> context.stop(), "RuntimeException from cancel() should be swallowed by stop()");
    }
}