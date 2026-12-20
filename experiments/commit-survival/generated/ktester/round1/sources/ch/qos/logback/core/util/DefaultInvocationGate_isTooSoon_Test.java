package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.util.DefaultInvocationGate.DEFAULT_MASK;
import static ch.qos.logback.core.util.DefaultInvocationGate.MASK_DECREASE_RIGHT_SHIFT_COUNT;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultInvocationGate_isTooSoon_Test {

    private static final long MIN_DELAY = 4L;

    private static final long MAX_DELAY = 8L;

    private DefaultInvocationGate gate;

    private long currentTime;

    @BeforeEach
    void setupBeforeEach() {
        // start each test at time 0 with deterministic thresholds
        currentTime = 0L;
        gate = new DefaultInvocationGate(MIN_DELAY, MAX_DELAY, currentTime);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test at the moment.
        gate = null;
    }

    /**
     * Helper that sets a private field via reflection.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> maskMatchTrueIncreaseMaskProvider() {
        return Stream.of(Arguments.of(// currentTime
        1000L, "maskMatch true, increaseMask called, limits updated"));
    }

    private static Stream<Arguments> maskMatchTrueNoIncreaseMaskProvider() {
        return Stream.of(Arguments.of(2500L, "maskMatch true, currentTime >= lowerLimitForMaskMatch, increaseMask NOT called"));
    }

    private static Stream<Arguments> maskMatchFalseWithinUpperLimitProvider() {
        return Stream.of(Arguments.of(500L, "maskMatch false, currentTime <= upperLimitForNoMaskMatch, no decrease, returns true"));
    }

    private static Stream<Arguments> maskMatchFalseExceedsUpperLimitProvider() {
        return Stream.of(Arguments.of(1500L, "maskMatch false, currentTime > upperLimitForNoMaskMatch, decreaseMask called"));
    }

    private static Stream<Arguments> maskMatchTrueCurrentTimeEqualsLowerLimitProvider() {
        return Stream.of(Arguments.of(2000L, "maskMatch true, currentTime == lowerLimitForMaskMatch, increaseMask NOT called"));
    }

    private static Stream<Arguments> maskMatchFalseCurrentTimeEqualsUpperLimitProvider() {
        return Stream.of(Arguments.of(1000L, "maskMatch false, currentTime == upperLimitForNoMaskMatch, decreaseMask NOT called"));
    }

    private static Stream<Arguments> maskMatchTrueWithNonDefaultMaskProvider() {
        return Stream.of(Arguments.of(3000L, "maskMatch true with mask=0x3, increaseMask NOT called"));
    }

    private static Stream<Arguments> maskMatchFalseWithNonDefaultMaskDecreaseMaskProvider() {
        return Stream.of(Arguments.of(2500L, "maskMatch false with mask=0x3, decreaseMask called"));
    }

    @Test
    void maskIncreasesWhenCallsAreTooFrequent() {
        // The mask should increase after {@code DEFAULT_MASK} consecutive
        // calls that all return {@code true} (i.e. “too soon”).
        for (int i = 0; i < DEFAULT_MASK; i++) {
            assertTrue(gate.isTooSoon(currentTime), "Call #" + i + " should be considered too soon");
        }
        // The next call must be allowed (returns false) and the mask must have grown.
        assertFalse(gate.isTooSoon(currentTime), "The call after the mask match should be allowed");
        assertTrue(gate.getMask() > DEFAULT_MASK, "Mask should have increased from its default value");
    }

    @Test
    void maskDecreasesWhenCallsAreTooInfrequent() {
        // Move time far beyond the upper limit so that a call is not “too soon”.
        long farFuture = currentTime + MAX_DELAY + 1;
        assertFalse(gate.isTooSoon(farFuture), "Call after a long pause should not be too soon");
        assertTrue(gate.getMask() < DEFAULT_MASK, "Mask should have decreased after an infrequent call");
    }

    @Test
    void maskCanDropAllTheWayToZero() {
        int expectedMask = DEFAULT_MASK;
        long time = currentTime;
        // Repeatedly invoke with a large pause until the mask reaches zero.
        while (expectedMask > 0) {
            time += MAX_DELAY + 1;
            assertFalse(gate.isTooSoon(time), "Call with large pause should be allowed");
            expectedMask = expectedMask >> MASK_DECREASE_RIGHT_SHIFT_COUNT;
            assertEquals(expectedMask, gate.getMask(), "Mask should have been right‑shifted");
        }
        // Verify that once the mask is zero it stays zero.
        assertEquals(0, gate.getMask(), "Mask must be zero after sufficient decreases");
        time += MAX_DELAY + 1;
        assertFalse(gate.isTooSoon(time), "Further calls must still be allowed");
        assertEquals(0, gate.getMask(), "Mask must remain zero");
    }

    @Test
    void invocationCounterIsMonotonicallyIncreasing() {
        long previous = gate.getInvocationCounter();
        for (int i = 0; i < 10; i++) {
            gate.isTooSoon(currentTime);
            long current = gate.getInvocationCounter();
            assertTrue(current > previous, "Invocation counter must increase on each call");
            previous = current;
        }
    }

    @Test
    void stableRateKeepsMaskConstant() {
        // Use thresholds equal to DEFAULT_MASK so that the gate should settle.
        long stableMin = DEFAULT_MASK;
        long stableMax = DEFAULT_MASK * 2;
        gate = new DefaultInvocationGate(stableMin, stableMax, currentTime);
        // Simulate a steady stream of calls spaced by 1 ms.
        for (int i = 0; i < 4 * stableMin; i++) {
            gate.isTooSoon(currentTime++);
            assertEquals(DEFAULT_MASK, gate.getMask(), "Mask should stay at the default value under steady load");
        }
    }

    @Test
    void firstCallIsAlwaysTooSoonWhenCurrentTimeIsAtLowerLimit() {
        // The constructor sets lowerLimitForMaskMatch = currentTime + minDelayThreshold.
        // With currentTime == 0 and minDelayThreshold == MIN_DELAY,
        // the first call with currentTime == 0 is before the lower limit,
        // therefore it should be considered “too soon”.
        assertTrue(gate.isTooSoon(0L), "First call at time 0 must be too soon");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("maskMatchTrueIncreaseMaskProvider")
    void testMaskMatchTrue_IncreaseMask(long currentTime, String description) {
        // Arrange – force maskMatch true (invocationCounter & mask == mask)
        // 15 & 0xf == 0xf
        setField(gate, "invocationCounter", 15L);
        setField(gate, "mask", DEFAULT_MASK);
        // currentTime < lower limit
        setField(gate, "lowerLimitForMaskMatch", 2000L);
        long maskBefore = gate.getMask();
        // Act
        boolean result = gate.isTooSoon(currentTime);
        // Assert
        assertFalse(result, "When mask matches and time < lower limit, method must return false");
        assertTrue(gate.getMask() > maskBefore, "Mask should have been increased because the call was too frequent");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("maskMatchTrueNoIncreaseMaskProvider")
    void testMaskMatchTrue_NoIncreaseMask(long currentTime, String description) {
        // maskMatch true
        setField(gate, "invocationCounter", 15L);
        setField(gate, "mask", DEFAULT_MASK);
        // currentTime >= limit
        setField(gate, "lowerLimitForMaskMatch", 2000L);
        long maskBefore = gate.getMask();
        boolean result = gate.isTooSoon(currentTime);
        assertFalse(result, "When mask matches and time >= lower limit, method must return false");
        assertEquals(maskBefore, gate.getMask(), "Mask must stay unchanged because increaseMask should not be invoked");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("maskMatchFalseWithinUpperLimitProvider")
    void testMaskMatchFalse_WithinUpperLimit_ReturnTrue(long currentTime, String description) {
        // maskMatch false
        setField(gate, "invocationCounter", 0L);
        setField(gate, "mask", DEFAULT_MASK);
        // currentTime <= limit
        setField(gate, "upperLimitForNoMaskMatch", 1000L);
        long maskBefore = gate.getMask();
        boolean result = gate.isTooSoon(currentTime);
        assertTrue(result, "When mask does not match and time <= upper limit, should be too soon (true)");
        assertEquals(maskBefore, gate.getMask(), "Mask must stay unchanged because decreaseMask should not be invoked");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("maskMatchFalseExceedsUpperLimitProvider")
    void testMaskMatchFalse_ExceedsUpperLimit_DecreaseMask(long currentTime, String description) {
        // maskMatch false
        setField(gate, "invocationCounter", 1L);
        setField(gate, "mask", DEFAULT_MASK);
        // currentTime > limit
        setField(gate, "upperLimitForNoMaskMatch", 1000L);
        long maskBefore = gate.getMask();
        boolean result = gate.isTooSoon(currentTime);
        assertFalse(result, "When mask does not match and time > upper limit, should not be too soon (false)");
        long expectedMask = maskBefore >> MASK_DECREASE_RIGHT_SHIFT_COUNT;
        assertEquals(expectedMask, gate.getMask(), "Mask should have been right‑shifted because decreaseMask must be invoked");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("maskMatchTrueCurrentTimeEqualsLowerLimitProvider")
    void testMaskMatchTrue_CurrentTimeEqualsLowerLimit_Edge(long currentTime, String description) {
        // 31 & 0xf == 0xf
        setField(gate, "invocationCounter", 31L);
        setField(gate, "mask", DEFAULT_MASK);
        // equal to currentTime
        setField(gate, "lowerLimitForMaskMatch", 2000L);
        long maskBefore = gate.getMask();
        boolean result = gate.isTooSoon(currentTime);
        assertFalse(result, "When mask matches and time equals lower limit, should return false");
        assertEquals(maskBefore, gate.getMask(), "Mask must remain unchanged because increaseMask must not be triggered");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("maskMatchFalseCurrentTimeEqualsUpperLimitProvider")
    void testMaskMatchFalse_CurrentTimeEqualsUpperLimit_Edge(long currentTime, String description) {
        // maskMatch false
        setField(gate, "invocationCounter", 2L);
        setField(gate, "mask", DEFAULT_MASK);
        // equal to currentTime
        setField(gate, "upperLimitForNoMaskMatch", 1000L);
        long maskBefore = gate.getMask();
        boolean result = gate.isTooSoon(currentTime);
        assertTrue(result, "When mask does not match and time equals upper limit, should be too soon (true)");
        assertEquals(maskBefore, gate.getMask(), "Mask must stay unchanged because decreaseMask must not be called");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("maskMatchTrueWithNonDefaultMaskProvider")
    void testMaskMatchTrue_WithNonDefaultMask(long currentTime, String description) {
        setField(gate, "mask", 0x3L);
        // 3 & 0x3 == 0x3
        setField(gate, "invocationCounter", 3L);
        // currentTime > limit
        setField(gate, "lowerLimitForMaskMatch", 2000L);
        long maskBefore = gate.getMask();
        boolean result = gate.isTooSoon(currentTime);
        assertFalse(result, "Mask matches and time > lower limit → should return false");
        assertEquals(maskBefore, gate.getMask(), "Mask must stay unchanged because increaseMask should not be invoked");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("maskMatchFalseWithNonDefaultMaskDecreaseMaskProvider")
    void testMaskMatchFalse_WithNonDefaultMask_DecreaseMask(long currentTime, String description) {
        setField(gate, "mask", 0x3L);
        // 4 & 0x3 == 0x0 (no match)
        setField(gate, "invocationCounter", 4L);
        // currentTime > limit
        setField(gate, "upperLimitForNoMaskMatch", 2000L);
        long maskBefore = gate.getMask();
        boolean result = gate.isTooSoon(currentTime);
        assertFalse(result, "Mask does not match and time > upper limit → should return false");
        long expectedMask = maskBefore >> MASK_DECREASE_RIGHT_SHIFT_COUNT;
        assertEquals(expectedMask, gate.getMask(), "Mask should have been right‑shifted because decreaseMask must be invoked");
    }
}
