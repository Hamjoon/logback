package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.util.DefaultInvocationGate.DEFAULT_MASK;
import static ch.qos.logback.core.util.DefaultInvocationGate.MASK_DECREASE_RIGHT_SHIFT_COUNT;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class DefaultInvocationGate_getMask_Test {

    private static final long MIN_DELAY = 4L;

    private static final long MAX_DELAY = 8L;

    private DefaultInvocationGate gate;

    private long currentTime;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test from a clean state.
        currentTime = 0L;
        gate = new DefaultInvocationGate(MIN_DELAY, MAX_DELAY, currentTime);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        gate = null;
    }

    /**
     * Helper that uses reflection to set the private volatile {@code mask}
     * field of a {@link DefaultInvocationGate} instance.
     */
    private static void setMaskViaReflection(DefaultInvocationGate gate, long value) throws Exception {
        Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
        maskField.setAccessible(true);
        maskField.setLong(gate, value);
    }

    @Test
    void maskIsDefaultOnConstruction() {
        assertEquals(DEFAULT_MASK, gate.getMask(), "Mask should be the default value immediately after construction");
    }

    @Test
    void maskIncreasesAfterRepeatedTooSoonCalls() {
        // Repeatedly invoke isTooSoon() while we are still within the lower limit.
        for (int i = 0; i < DEFAULT_MASK; i++) {
            assertTrue(gate.isTooSoon(currentTime), "Call #" + i + " should be considered too soon");
        }
        // One more call should be allowed, causing the mask to increase.
        assertFalse(gate.isTooSoon(currentTime), "After enough rapid calls the gate should allow execution");
        assertTrue(gate.getMask() > DEFAULT_MASK, "Mask should have increased after rapid invocations");
    }

    @Test
    void maskDecreasesAfterInfrequentCalls() {
        // Move time far enough forward so the call is not too soon.
        currentTime += MAX_DELAY + 1;
        assertFalse(gate.isTooSoon(currentTime), "Call after a long pause should not be too soon");
        long previousMask = gate.getMask();
        assertTrue(previousMask > 0, "Mask should be positive before decrease");
        assertTrue(gate.getMask() < previousMask, "Mask should decrease after an infrequent call");
    }

    @Test
    void maskCanDropAllTheWayToZero() {
        long expectedMask = DEFAULT_MASK;
        // Repeatedly pause long enough to trigger mask reduction.
        while (expectedMask > 0) {
            currentTime += MAX_DELAY + 1;
            assertFalse(gate.isTooSoon(currentTime), "Call after a long pause should not be too soon");
            long actualMask = gate.getMask();
            assertTrue(actualMask <= expectedMask, "Mask should not increase during infrequent calls");
            expectedMask = expectedMask >> MASK_DECREASE_RIGHT_SHIFT_COUNT;
        }
        assertEquals(0L, gate.getMask(), "Mask should eventually reach zero after many infrequent calls");
        // Even after mask is zero, the gate must still reject a too‑soon call.
        assertFalse(gate.isTooSoon(currentTime), "With mask zero, a call should still be allowed (i.e., not too soon)");
    }

    /**
     * Verify that a newly constructed gate returns {@link #DEFAULT_MASK}
     * when {@code getMask()} is called before any modifications.
     */
    @Test
    void defaultMaskValue() {
        assertEquals(0xfL, gate.getMask(), "A freshly constructed gate must return the DEFAULT_MASK (0xf)");
    }

    /**
     * Sequentially write distinct values to the volatile {@code mask} field
     * and verify that {@code getMask()} observes each write.
     */
    @ParameterizedTest(name = "mask set to 0x{0}")
    @ValueSource(longs = { 0x1L, 0x2L, 0x3L })
    void maskUpdateSequential(long newMask) throws Exception {
        setMaskViaReflection(gate, newMask);
        assertEquals(newMask, gate.getMask(), "getMask() should return the value that was written via reflection");
    }

    /**
     * Test boundary values for the {@code mask} field, including zero,
     * {@link Long#MAX_VALUE}, {@code -1} and {@link Long#MIN_VALUE}.
     */
    @ParameterizedTest(name = "mask set to {0}")
    @ValueSource(longs = { 0L, Long.MAX_VALUE, -1L, Long.MIN_VALUE })
    void maskBoundaryValues(long newMask) throws Exception {
        setMaskViaReflection(gate, newMask);
        assertEquals(newMask, gate.getMask(), "Boundary value should be reflected correctly by getMask()");
    }

    /**
     * After setting a distinctive bit‑pattern, pause briefly to give the
     * JVM a chance to enforce any memory barriers, then verify that the
     * pattern is observed.
     */
    @Test
    void maskVisibilityAfterDelay() throws Exception {
        long pattern = 0x5A5A5A5A5A5A5A5AL;
        setMaskViaReflection(gate, pattern);
        // Short pause – not strictly necessary for volatile, but mirrors the test description.
        Thread.sleep(10);
        assertEquals(pattern, gate.getMask(), "The distinctive pattern should be visible after a short delay");
    }

    /**
     * Without ever modifying the {@code mask} field, repeated calls to
     * {@code getMask()} must consistently return the default value.
     */
    @Test
    void maskUnchangedWhenNoWrite() {
        for (int i = 0; i < 100; i++) {
            assertEquals(DEFAULT_MASK, gate.getMask(), "Mask should remain unchanged (DEFAULT_MASK) when no writes occur");
        }
    }

    /**
     * Demonstrates the visibility guarantees of the volatile {@code mask}
     * field under concurrent writes and reads.
     *
     * <p>A writer thread repeatedly cycles through a set of values
     * (0x1, 0x2, 0x3) using reflection. A reader thread continuously calls
     * {@code getMask()} and records the values it sees. After a short
     * execution window the test asserts that each of the written values
     * has been observed at least once.</p>
     */
    @Test
    void concurrentMaskUpdates() throws Exception {
        final long[] valuesToWrite = { 0x1L, 0x2L, 0x3L };
        final Set<Long> observed = Collections.newSetFromMap(new ConcurrentHashMap<>());
        final AtomicBoolean running = new AtomicBoolean(true);
        final CountDownLatch startLatch = new CountDownLatch(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        // Writer task – updates the volatile field via reflection.
        Runnable writer = () -> {
            try {
                // signal ready
                startLatch.countDown();
                // wait for reader to be ready
                startLatch.await();
                int idx = 0;
                while (running.get()) {
                    setMaskViaReflection(gate, valuesToWrite[idx]);
                    idx = (idx + 1) % valuesToWrite.length;
                    // Small pause to avoid a tight loop that could starve the reader.
                    Thread.yield();
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        // Reader task – continuously reads the mask.
        Runnable reader = () -> {
            try {
                // signal ready
                startLatch.countDown();
                // wait for writer to be ready
                startLatch.await();
                while (running.get()) {
                    observed.add(gate.getMask());
                    // Again, a tiny pause to keep CPU usage reasonable.
                    Thread.yield();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        // Start both tasks.
        executor.submit(writer);
        executor.submit(reader);
        // Let them run for a short but sufficient period.
        Thread.sleep(200);
        running.set(false);
        executor.shutdownNow();
        executor.awaitTermination(1, TimeUnit.SECONDS);
        // Verify that each value written by the writer was observed by the reader.
        for (long expected : valuesToWrite) {
            assertTrue(observed.contains(expected), String.format("Reader should have observed value 0x%x written by writer", expected));
        }
    }
}
