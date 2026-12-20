package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

class ContextBase_getBirthTime_Test {

    private ContextBase context;

    private long beforeCreation;

    @BeforeEach
    void setupBeforeEach() {
        // Capture the time just before constructing the ContextBase instance.
        beforeCreation = System.currentTimeMillis();
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        context = null;
    }

    /**
     * The birth time should be set at construction time and be close to the
     * system clock at that moment. Because the exact millisecond cannot be
     * guaranteed (the constructor may take a few milliseconds), we allow a
     * small tolerance.
     */
    @Test
    void getBirthTime_returnsTimeOfConstruction() {
        long birthTime = context.getBirthTime();
        // The birth time must be >= the time captured before construction.
        assertTrue(birthTime >= beforeCreation, "birthTime should not be earlier than the moment before construction");
        // Also it should be reasonably close to the current time (within 2 seconds).
        long now = System.currentTimeMillis();
        long diff = Math.abs(now - birthTime);
        assertTrue(diff <= Duration.ofSeconds(2).toMillis(), "birthTime should be within 2 seconds of the current time, diff=" + diff + " ms");
    }

    /**
     * Verify that successive ContextBase instances have distinct birth times.
     */
    @Test
    void successiveInstances_haveDifferentBirthTimes() throws InterruptedException {
        long firstBirth = context.getBirthTime();
        // Ensure a measurable time gap.
        Thread.sleep(5);
        ContextBase secondContext = new ContextBase();
        long secondBirth = secondContext.getBirthTime();
        assertNotEquals(firstBirth, secondBirth, "Two different ContextBase instances should have different birth times");
        // Clean up
        secondContext = null;
    }

    /**
     * Two consecutive calls on the same instance must return the identical value,
     * proving immutability after construction.
     */
    @Test
    void consecutiveCalls_returnIdenticalValue() {
        long first = context.getBirthTime();
        long second = context.getBirthTime();
        assertEquals(first, second, "Multiple calls to getBirthTime() must return the same value");
    }

    /**
     * After setting the private {@code birthTime} field via reflection,
     * {@code getBirthTime()} must return the injected constant.
     */
    @Test
    void getBirthTime_reflectionManipulation_returnsInjectedValue() throws Exception {
        // Known constant to inject.
        final long injected = 123_456_789L;
        // Use reflection to modify the private field.
        Field birthTimeField = ContextBase.class.getDeclaredField("birthTime");
        birthTimeField.setAccessible(true);
        birthTimeField.setLong(context, injected);
        long actual = context.getBirthTime();
        assertEquals(injected, actual, "After reflection injection, getBirthTime() should return the injected constant");
    }

    /**
     * {@code reset()} should re‑initialise {@code birthTime} to the current time.
     */
    @Test
    void getBirthTime_afterReset_reflectsNewTimestamp() throws InterruptedException {
        long beforeReset = context.getBirthTime();
        // Small pause to ensure the new timestamp differs.
        Thread.sleep(10);
        // Expected to set birthTime = System.currentTimeMillis()
        context.reset();
        long afterReset = context.getBirthTime();
        assertTrue(afterReset >= beforeReset, "Birth time after reset should be >= the previous birth time");
        long now = System.currentTimeMillis();
        long diff = Math.abs(now - afterReset);
        assertTrue(diff <= Duration.ofSeconds(2).toMillis(), "Birth time after reset should be close to the current time, diff=" + diff + " ms");
    }

    @Test
    void getBirthTime_lifecycleOperations_doNotChangeValue() {
        long original = context.getBirthTime();
        // Call LifeCycle methods – they should have no effect on birthTime.
        context.start();
        context.stop();
        long afterLifecycle = context.getBirthTime();
        assertEquals(original, afterLifecycle, "Calling start() / stop() must not alter the birth time");
    }

    @Test
    void getBirthTime_concurrentReads_allThreadsSeeSameValue() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Future<Long>> futures = new ArrayList<>();
        // Submit many tasks that simply read the birth time.
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> context.getBirthTime()));
        }
        // Gather results.
        List<Long> results = new ArrayList<>();
        for (Future<Long> f : futures) {
            results.add(f.get(1, TimeUnit.SECONDS));
        }
        executor.shutdownNow();
        // All values must be identical.
        long expected = context.getBirthTime();
        for (Long value : results) {
            assertEquals(expected, value, "All concurrent reads must return the same birth time");
        }
    }

    @Test
    void getBirthTime_afterPropertyAndObjectManipulation_staysUnchanged() {
        long original = context.getBirthTime();
        // Mutate propertyMap
        context.putProperty("key1", "value1");
        // update
        context.putProperty("key1", "value2");
        context.putProperty("key2", "value3");
        // Mutate objectMap (removeObject is public)
        Object dummy = new Object();
        context.putObject("objKey", dummy);
        context.removeObject("objKey");
        long afterMutations = context.getBirthTime();
        assertEquals(original, afterMutations, "Modifying properties or objects must not change the birth time");
    }

    @Test
    void getBirthTime_afterAddingScheduledFuture_staysUnchanged() {
        long original = context.getBirthTime();
        // Create a mock ScheduledFuture – we don't need real scheduling.
        @SuppressWarnings("unchecked")
        ScheduledFuture<?> mockFuture = (ScheduledFuture<?>) Mockito.mock(ScheduledFuture.class);
        Mockito.when(mockFuture.isDone()).thenReturn(false);
        // Add the mock to the context.
        context.addScheduledFuture(mockFuture);
        long afterAdd = context.getBirthTime();
        assertEquals(original, afterAdd, "Adding a ScheduledFuture must not alter the birth time");
    }
}
