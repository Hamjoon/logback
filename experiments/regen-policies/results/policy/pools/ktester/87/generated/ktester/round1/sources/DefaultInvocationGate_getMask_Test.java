package ch.qos.logback.core.util;

import static ch.qos.logback.core.util.DefaultInvocationGate.DEFAULT_MASK;
import static ch.qos.logback.core.util.DefaultInvocationGate.MASK_DECREASE_RIGHT_SHIFT_COUNT;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link DefaultInvocationGate#getMask()}.
 *
 * <p>All tests are written with JUnit 5 and Mockito (the latter is kept only because the
 * original template used {@code @ExtendWith(MockitoExtension.class)}).</p>
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>Default value after construction.</li>
 *   <li>Behaviour after the private {@code mask} field is changed via reflection.</li>
 *   <li>Instance isolation – each gate keeps its own mask.</li>
 *   <li>Extreme mask values (Long.MAX_VALUE / Long.MIN_VALUE).</li>
 *   <li>Ensuring other public methods do not unintentionally modify the mask.</li>
 *   <li>Visibility of the {@code volatile} mask across threads.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class) // retained from the template
class DefaultInvocationGate_getMask_Test {

    private DefaultInvocationGate gate;
    private long currentTime;
    private long minDelayThreshold;
    private long maxDelayThreshold;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Baseline values – can be overridden inside individual tests.
        currentTime = 0L;
        minDelayThreshold = 4L;
        maxDelayThreshold = 8L;
        gate = new DefaultInvocationGate(minDelayThreshold, maxDelayThreshold, currentTime);
    }

    @AfterEach
    void teardownAfterEach() {
        gate = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to release.
    }

    /* --------------------------------------------------------------
     * Existing tests from the original template (unchanged)
     * -------------------------------------------------------------- */

    @Test
    void defaultMaskIsReturnedImmediatelyAfterConstruction() {
        assertEquals(DEFAULT_MASK, gate.getMask(),
                "Mask should be the default value right after construction");
    }

    @Test
    void maskIncreasesWhenCallsAreTooFrequent() {
        // Repeatedly invoke isTooSoon so that the gate decides the calls are "too soon".
        for (int i = 0; i < DEFAULT_MASK; i++) {
            assertTrue(gate.isTooSoon(currentTime), "Call #" + i + " should be considered too soon");
        }
        // The next call should be allowed, which triggers a mask increase.
        assertFalse(gate.isTooSoon(currentTime), "After the threshold the call should be allowed");
        assertTrue(gate.getMask() > DEFAULT_MASK,
                "Mask should have increased after a burst of rapid calls");
    }

    @Test
    void maskRemainsStableWhenInvocationsAreAtSteadyRate() {
        // Choose thresholds that make the steady rate equal to the default mask.
        minDelayThreshold = DEFAULT_MASK;
        maxDelayThreshold = DEFAULT_MASK * 2;
        gate = new DefaultInvocationGate(minDelayThreshold, maxDelayThreshold, currentTime);

        for (int t = 0; t < 4 * minDelayThreshold; t++) {
            gate.isTooSoon(currentTime++);
            assertEquals(DEFAULT_MASK, gate.getMask(),
                    "Mask should stay at the default value during steady invocations");
        }
    }

    @Test
    void maskDecreasesWhenCallsAreInfrequent() {
        // Move the clock far enough forward so that the call is NOT "too soon".
        currentTime += maxDelayThreshold + 1;
        assertFalse(gate.isTooSoon(currentTime), "Call after a long pause should not be too soon");
        assertTrue(gate.getMask() < DEFAULT_MASK,
                "Mask should have decreased after an infrequent call");
    }

    @Test
    void maskCanDropAllTheWayToZero() {
        int expectedMask = (int) DEFAULT_MASK;
        // Keep invoking with a large enough gap to force repeated decreases.
        do {
            currentTime += maxDelayThreshold + 1;
            assertFalse(gate.isTooSoon(currentTime), "Call after a long pause should not be too soon");
            int actualMask = (int) gate.getMask();
            assertTrue(actualMask <= expectedMask,
                    "Mask should never increase during the decreasing phase");
            expectedMask = expectedMask >> MASK_DECREASE_RIGHT_SHIFT_COUNT;
        } while (expectedMask > 0);

        // After the loop the mask must be exactly zero.
        assertEquals(0, gate.getMask(),
                "Mask should have dropped to zero after enough infrequent calls");
        // Even after reaching zero, a call should still be allowed.
        assertFalse(gate.isTooSoon(currentTime),
                "Gate must remain permissive when mask is zero");
    }

    /* --------------------------------------------------------------
     * New tests derived from the JSON test specification
     * -------------------------------------------------------------- */

    /**
     * Helper that uses reflection to set the private volatile {@code mask} field.
     */
    private static void setMaskViaReflection(DefaultInvocationGate target, long newMask) {
        try {
            Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
            maskField.setAccessible(true);
            maskField.setLong(target, newMask);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set mask via reflection", e);
        }
    }

    /* ---------- Group: Default mask value ---------- */

    @Test
    void defaultMaskValueIsReturned() {
        // The constructor used in @BeforeEach already created the instance.
        assertEquals(DEFAULT_MASK, gate.getMask(),
                "When a new DefaultInvocationGate instance is created, the internal mask field is initialized to DEFAULT_MASK.");
    }

    /* ---------- Group: Mask after modification ---------- */

    @ParameterizedTest(name = "[{index}] set mask to {0}")
    @MethodSource("maskModificationProvider")
    void maskReflectivelyModified_ReturnsUpdatedValue(long newMask, long expected) {
        setMaskViaReflection(gate, newMask);
        assertEquals(expected, gate.getMask(),
                "After changing the private volatile field `mask` via reflection, getMask() must return the updated value.");
    }

    private static Stream<Arguments> maskModificationProvider() {
        return Stream.of(
                Arguments.of(0x12345678ABCDL, 0x12345678ABCDL),
                Arguments.of(-1L, -1L),
                Arguments.of(0L, 0L)
        );
    }

    /* ---------- Group: Instance isolation ---------- */

    @Test
    void eachInstanceMaintainsItsOwnMask() {
        DefaultInvocationGate gateA = new DefaultInvocationGate(minDelayThreshold, maxDelayThreshold, currentTime);
        DefaultInvocationGate gateB = new DefaultInvocationGate(minDelayThreshold, maxDelayThreshold, currentTime);

        long newMaskA = 0xAAAAAAAAAAAAAL;
        setMaskViaReflection(gateA, newMaskA);

        assertEquals(newMaskA, gateA.getMask(),
                "Instance A should reflect the mask set via reflection.");
        assertEquals(DEFAULT_MASK, gateB.getMask(),
                "Instance B must remain untouched and return the default mask.");
    }

    /* ---------- Group: Extreme mask values ---------- */

    @ParameterizedTest(name = "[{index}] set mask to {0}")
    @MethodSource("extremeMaskProvider")
    void extremeMaskValuesAreHandledCorrectly(long newMask, long expected) {
        setMaskViaReflection(gate, newMask);
        assertEquals(expected, gate.getMask(),
                "getMask() must return the exact extreme value that was set.");
    }

    private static Stream<Arguments> extremeMaskProvider() {
        return Stream.of(
                Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE),
                Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE)
        );
    }

    /* ---------- Group: Mask after invoking other methods ---------- */

    @Test
    void maskUnchangedAfterOtherPublicCalls() {
        // Ensure we start from the default mask.
        assertEquals(DEFAULT_MASK, gate.getMask());

        // Call other public methods that should not affect the mask.
        long counter = gate.getInvocationCounter(); // value not relevant for this test
        boolean tooSoon = gate.isTooSoon(System.currentTimeMillis()); // also not relevant

        // Verify that mask is still the default.
        assertEquals(DEFAULT_MASK, gate.getMask(),
                "Calling other public methods must not alter the mask.");
        // Suppress unused variable warnings.
        assertNotNull(counter);
        assertTrue(tooSoon || !tooSoon); // dummy assertion to use the variable
    }

    /* ---------- Group: Concurrent modification visibility ---------- */

    @Test
    void volatileMaskIsVisibleAcrossThreads() throws InterruptedException {
        final long initialMask = DEFAULT_MASK;
        final long newMask = 0x5555555555555L;
        final AtomicBoolean changeObserved = new AtomicBoolean(false);

        // Background thread that updates the mask after a short pause.
        Thread updater = new Thread(() -> {
            try {
                Thread.sleep(50); // ensure the main thread is already looping
                setMaskViaReflection(gate, newMask);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        updater.start();

        // Main thread keeps reading until it sees the new value.
        long observed = gate.getMask();
        long timeout = System.currentTimeMillis() + 2000; // 2‑second safety net
        while (observed == initialMask && System.currentTimeMillis() < timeout) {
            observed = gate.getMask();
        }

        if (observed != newMask) {
            fail("Expected to observe mask value 0x" + Long.toHexString(newMask) +
                    " but observed 0x" + Long.toHexString(observed));
        }

        // Clean‑up
        updater.join();
    }
}