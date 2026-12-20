package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.util.DefaultInvocationGate.DEFAULT_MASK;
import static ch.qos.logback.core.util.DefaultInvocationGate.MASK_DECREASE_RIGHT_SHIFT_COUNT;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultInvocationGate_getMask_Test {

    /**
     * Instance under test – created before each test method.
     */
    private DefaultInvocationGate gate;

    /**
     * Common parameters used by the default setup.
     */
    private static final long DEFAULT_CURRENT_TIME = 0L;

    private static final long DEFAULT_MIN_DELAY = 4L;

    private static final long DEFAULT_MAX_DELAY = 8L;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the gate with deterministic thresholds and a fixed time base.
        gate = new DefaultInvocationGate(DEFAULT_MIN_DELAY, DEFAULT_MAX_DELAY, DEFAULT_CURRENT_TIME);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required but keeps the pattern clear.
        gate = null;
    }

    /**
     * Helper that uses reflection to set the private volatile {@code mask} field.
     */
    private void setMaskViaReflection(long newMask) throws Exception {
        Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
        maskField.setAccessible(true);
        maskField.setLong(gate, newMask);
    }

    /**
     * Parameter source for reflection‑based mask modifications.
     */
    private static Stream<Arguments> maskValuesProvider() {
        return Stream.of(Arguments.of(0x1234L, 0x1234L), Arguments.of(0L, 0L), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of(-1L, -1L));
    }

    /**
     * Verify that a newly created gate reports the default mask.
     */
    @Test
    void getMask_returnsDefaultMaskOnConstruction() {
        assertEquals(DEFAULT_MASK, gate.getMask(), "Mask should be the default value immediately after construction.");
    }

    /**
     * When calls are made more frequently than the minimum delay,
     * the internal mask should increase after the threshold defined by {@code DEFAULT_MASK}.
     */
    @Test
    void getMask_increasesAfterRepeatedTooSoonCalls() {
        // Simulate a burst of calls at time 0 (i.e., always “too soon”).
        for (int i = 0; i < DEFAULT_MASK; i++) {
            assertTrue(gate.isTooSoon(0), "Call #" + i + " should be considered too soon.");
        }
        // The next call should be allowed and cause the mask to grow.
        assertFalse(gate.isTooSoon(0), "After the burst the gate should allow the call.");
        assertTrue(gate.getMask() > DEFAULT_MASK, "Mask should have increased beyond the default after repeated too‑soon calls.");
    }

    /**
     * If invocations are spaced out beyond the maximum delay,
     * the mask should decrease (right‑shifted) accordingly.
     */
    @Test
    void getMask_decreasesAfterInfrequentCalls() {
        long currentTime = DEFAULT_CURRENT_TIME;
        // First call is allowed (not too soon) because we start at time 0.
        assertFalse(gate.isTooSoon(currentTime));
        // Advance time beyond the max delay to trigger a mask decrease.
        currentTime += DEFAULT_MAX_DELAY + 1;
        assertFalse(gate.isTooSoon(currentTime), "Call after a long pause should not be too soon.");
        assertTrue(gate.getMask() < DEFAULT_MASK, "Mask should have decreased after an infrequent invocation.");
    }

    /**
     * Repeated long pauses should eventually drop the mask to zero.
     */
    @Test
    void getMask_canDropToZeroWithSufficientInfrequentInvocations() {
        long currentTime = DEFAULT_CURRENT_TIME;
        int currentMask = (int) DEFAULT_MASK;
        // Keep moving forward in time far enough to cause a decrease each iteration.
        while (currentMask > 0) {
            currentTime += DEFAULT_MAX_DELAY + 1;
            assertFalse(gate.isTooSoon(currentTime), "Call after a long pause should not be too soon.");
            assertTrue(gate.getMask() <= currentMask, "Mask should not increase during infrequent calls.");
            currentMask = currentMask >> MASK_DECREASE_RIGHT_SHIFT_COUNT;
        }
        // After the loop the internal mask must be exactly zero.
        assertEquals(0, gate.getMask(), "Mask should be zero after enough spaced‑out invocations.");
        // Even after reaching zero, the gate must still report “not too soon”.
        assertFalse(gate.isTooSoon(currentTime), "Gate should continue to allow calls when mask is zero.");
    }

    /**
     * When the invocation rate matches the configured thresholds,
     * the mask should stay stable at the default value.
     */
    @Test
    void getMask_stableWhenRateIsWithinThresholds() {
        long currentTime = DEFAULT_CURRENT_TIME;
        // use a larger min delay to make the test deterministic
        long minDelay = DEFAULT_MASK;
        long maxDelay = DEFAULT_MASK * 2;
        // Re‑create the gate with the new thresholds.
        gate = new DefaultInvocationGate(minDelay, maxDelay, currentTime);
        // Simulate a steady stream of calls spaced exactly by 1 time unit.
        for (int t = 0; t < 4 * minDelay; t++) {
            gate.isTooSoon(currentTime++);
            assertEquals(DEFAULT_MASK, gate.getMask(), "Mask should remain at the default value during steady‑rate invocations.");
        }
    }

    /**
     * Verifies that {@code getMask()} returns exactly the value that was
     * force‑set via reflection, covering a range of typical, edge and
     * negative values.
     */
    @ParameterizedTest(name = "mask set to {0} should be returned as {1}")
    @MethodSource("maskValuesProvider")
    void getMask_reflectionModification_returnsSetValue(long newMaskValue, long expected) throws Exception {
        setMaskViaReflection(newMaskValue);
        assertEquals(expected, gate.getMask(), "getMask() must return the value that was set via reflection.");
    }

    /**
     * Idempotent reads: calling {@code getMask()} repeatedly must always
     * return the same value, both for the default mask and after a
     * reflective modification.
     */
    @Test
    void getMask_idempotentOnFreshInstance() {
        long first = gate.getMask();
        long second = gate.getMask();
        long third = gate.getMask();
        assertEquals(first, second, "Second call should return the same value as the first.");
        assertEquals(first, third, "Third call should also return the same value as the first.");
    }

    /**
     * Idempotent reads after a reflective change.
     */
    @Test
    void getMask_idempotentAfterReflection() throws Exception {
        long newMask = 0xABCDL;
        setMaskViaReflection(newMask);
        long first = gate.getMask();
        long second = gate.getMask();
        long third = gate.getMask();
        assertEquals(newMask, first, "First read must match the value set via reflection.");
        assertEquals(first, second, "Subsequent reads must be identical.");
        assertEquals(first, third, "All reads must be identical.");
    }

    /**
     * Demonstrates the visibility guarantees of the {@code volatile} mask
     * field when it is modified concurrently from different threads.
     * After both writer threads have finished, the main thread must see
     * *one* of the values that were written.
     */
    @Test
    void getMask_volatileVisibilityAcrossThreads() throws Exception {
        final long thread1Mask = 0x55L;
        final long thread2Mask = 0xAA55L;
        // Use a latch so that both threads start the write as close together as possible.
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Runnable writer1 = () -> {
            try {
                // wait for the signal to start
                startLatch.await();
                setMaskViaReflection(thread1Mask);
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable writer2 = () -> {
            try {
                startLatch.await();
                setMaskViaReflection(thread2Mask);
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        };
        executor.submit(writer1);
        executor.submit(writer2);
        // Release both writers simultaneously.
        startLatch.countDown();
        // Wait until both have finished.
        doneLatch.await();
        // Shutdown the executor (no new tasks needed).
        executor.shutdownNow();
        long observed = gate.getMask();
        boolean matchesEither = observed == thread1Mask || observed == thread2Mask;
        assertTrue(matchesEither, "Observed mask should be either 0x55L or 0xAA55L, but was: " + observed);
    }
}
