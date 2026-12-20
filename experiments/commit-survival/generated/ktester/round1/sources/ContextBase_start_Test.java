package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class ContextBase_start_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a clean ContextBase instance.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        context = null;
    }

    @Test
    @DisplayName("ContextBase is not started before start() is invoked")
    void initiallyNotStarted() {
        assertFalse(context.isStarted(), "A newly created ContextBase should report not started");
    }

    @Test
    @DisplayName("start() sets the started flag")
    void startSetsStartedFlag() {
        context.start();
        assertTrue(context.isStarted(), "After calling start(), ContextBase should report started");
    }

    @Test
    @DisplayName("start() is idempotent – multiple invocations keep the started flag true")
    void startIsIdempotent() {
        // first call
        context.start();
        assertTrue(context.isStarted(), "First start() should set started to true");
        // second call – should remain true and not throw
        context.start();
        assertTrue(context.isStarted(), "Second start() should leave started as true");
    }

    @Test
    @DisplayName("propertyMap, objectMap and scheduledFutures remain unchanged after start()")
    void startDoesNotMutateInternalCollections() {
        // Populate collections with known data
        context.putProperty("pKey", "pVal");
        context.putObject("oKey", new Object());
        // Create a mock ScheduledFuture instead of using @Mock on a local variable
        @SuppressWarnings("unchecked")
        ScheduledFuture<?> dummyFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(dummyFuture);
        // Capture snapshots
        Map<String, String> propsBefore = context.getCopyOfPropertyMap();
        Map<String, Object> objsBefore = new ConcurrentHashMap<>(context.objectMap);
        List<ScheduledFuture<?>> futuresBefore = new ArrayList<>(context.getCopyOfScheduledFutures());
        // Invoke start()
        context.start();
        // Verify collections are unchanged (size and content)
        assertEquals(propsBefore, context.getCopyOfPropertyMap(), "propertyMap must stay unchanged after start()");
        assertEquals(objsBefore, context.objectMap, "objectMap must stay unchanged after start()");
        assertEquals(futuresBefore, context.getCopyOfScheduledFutures(), "scheduledFutures must stay unchanged after start()");
    }

    @Test
    @DisplayName("name remains null after start()")
    void startDoesNotChangeName() {
        assertNull(context.getName(), "Default name should be null before start()");
        context.start();
        assertNull(context.getName(), "Name should remain null after start()");
    }

    @Test
    @DisplayName("isStarted() stays true after putProperty and putObject calls")
    void startedFlagPersistsAfterMutations() {
        context.start();
        assertTrue(context.isStarted(), "Pre‑condition: context must be started");
        context.putProperty("k", "v");
        context.putObject("o", new Object());
        assertTrue(context.isStarted(), "Started flag must stay true after mutating operations");
    }

    @Test
    @DisplayName("isStarted() returns true after stop() followed by start()")
    void startAfterStopReenablesContext() {
        // start → stop → start
        context.start();
        assertTrue(context.isStarted(), "Context should be started after first start()");
        // expected to set started = false
        context.stop();
        assertFalse(context.isStarted(), "Context should be stopped after stop()");
        context.start();
        assertTrue(context.isStarted(), "Context must be started again after calling start() post‑stop");
    }

    @Test
    @DisplayName("no exception is thrown when start() is called after stop()")
    void startAfterStopDoesNotThrow() {
        // stop on a fresh (non‑started) context, then start
        assertDoesNotThrow((Executable) context::stop, "Calling stop() on a fresh context should not throw");
        assertDoesNotThrow((Executable) context::start, "Calling start() after stop() must not throw");
        assertTrue(context.isStarted(), "After start() the context should report started");
    }

    @Test
    @DisplayName("isStarted() returns true after many concurrent start() invocations")
    void concurrentStartInvocationsSetStartedFlag() throws InterruptedException {
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        ConcurrentLinkedQueue<Throwable> errors = new ConcurrentLinkedQueue<>();
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal readiness
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                    context.start();
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Wait until all threads are ready, then release them simultaneously
        readyLatch.await();
        startLatch.countDown();
        doneLatch.await();
        executor.shutdownNow();
        assertTrue(errors.isEmpty(), () -> "No thread should throw an exception, but got: " + errors);
        assertTrue(context.isStarted(), "After concurrent start() calls the context must be started");
    }

    @Test
    @DisplayName("scheduledFutures list size remains unchanged after concurrent start() calls")
    void concurrentStartDoesNotAffectScheduledFutures() throws InterruptedException {
        // Prepare a single dummy ScheduledFuture using Mockito
        @SuppressWarnings("unchecked")
        ScheduledFuture<?> dummyFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(dummyFuture);
        int initialSize = context.getCopyOfScheduledFutures().size();
        assertEquals(1, initialSize, "Pre‑condition: exactly one scheduled future present");
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        ConcurrentLinkedQueue<Throwable> errors = new ConcurrentLinkedQueue<>();
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                    context.start();
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        readyLatch.await();
        startLatch.countDown();
        doneLatch.await();
        executor.shutdownNow();
        assertTrue(errors.isEmpty(), () -> "Concurrent start() should not throw, but got: " + errors);
        assertEquals(initialSize, context.getCopyOfScheduledFutures().size(), "Scheduled futures collection must stay unchanged after concurrent start() calls");
    }

    @ParameterizedTest(name = "Calling start() {0} times should leave isStarted() true")
    @ValueSource(ints = { 1, 2, 3, 5, 10 })
    @DisplayName("start() idempotence for various repetition counts")
    void startIdempotenceWithRepetitions(int repetitions) {
        for (int i = 0; i < repetitions; i++) {
            context.start();
        }
        assertTrue(context.isStarted(), "After " + repetitions + " start() calls the context must be started");
    }
}
