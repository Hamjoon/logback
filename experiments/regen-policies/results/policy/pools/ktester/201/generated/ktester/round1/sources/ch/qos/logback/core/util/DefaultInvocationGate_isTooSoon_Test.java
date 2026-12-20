package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.util.DefaultInvocationGate.DEFAULT_MASK;
import static ch.qos.logback.core.util.DefaultInvocationGate.MASK_DECREASE_RIGHT_SHIFT_COUNT;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefaultInvocationGate_isTooSoon_Test {

    /**
     * Instance under test – recreated before each test method.
     */
    private DefaultInvocationGate gate;

    /**
     * Thresholds used for the tests; they are deliberately small to keep the test fast.
     */
    private static final long MIN_DELAY_THRESHOLD = 4L;

    private static final long MAX_DELAY_THRESHOLD = 8L;

    /**
     * Logical “clock” that is advanced manually inside the tests.
     */
    private long currentTime;

    /**
     * Data holder for a single test case.
     */
    private static class TestCase {

        final long currentTime;

        // optional, null = leave as default
        final Long mask;

        // optional
        final Long invocationCounter;

        // optional
        final Long lowerLimit;

        // optional
        final Long upperLimit;

        final Boolean expectedReturn;

        // "increased", "decreased", "unchanged"
        final String expectedMaskChange;

        // null = don't check
        final Boolean expectLimitsUpdated;

        // optional
        final Long expectedInvocationCounterAfter;

        // optional (used for consecutive adjustments)
        final Long expectedFinalMask;

        TestCase(long currentTime, Long mask, Long invocationCounter, Long lowerLimit, Long upperLimit, Boolean expectedReturn, String expectedMaskChange, Boolean expectLimitsUpdated, Long expectedInvocationCounterAfter, Long expectedFinalMask) {
            this.currentTime = currentTime;
            this.mask = mask;
            this.invocationCounter = invocationCounter;
            this.lowerLimit = lowerLimit;
            this.upperLimit = upperLimit;
            this.expectedReturn = expectedReturn;
            this.expectedMaskChange = expectedMaskChange;
            this.expectLimitsUpdated = expectLimitsUpdated;
            this.expectedInvocationCounterAfter = expectedInvocationCounterAfter;
            this.expectedFinalMask = expectedFinalMask;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // start the logical clock at 0 for every test
        currentTime = 0L;
        // create a fresh gate instance with the chosen thresholds
        gate = new DefaultInvocationGate(MIN_DELAY_THRESHOLD, MAX_DELAY_THRESHOLD, currentTime);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        gate = null;
    }

    /**
     * Sets a private long field on {@code gate}.
     */
    private void setPrivateLong(String fieldName, long value) {
        try {
            Field f = DefaultInvocationGate.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.setLong(gate, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Reads a private long field from {@code gate}.
     */
    private long getPrivateLong(String fieldName) {
        try {
            Field f = DefaultInvocationGate.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getLong(gate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Supplies the test cases for the parameterised test.
     */
    private static Stream<TestCase> testCasesProvider() {
        return Stream.of(// 1. Mask match true – currentTime below lower limit (increaseMask triggered)
        new TestCase(// currentTime
        1000L, // mask
        (long) DEFAULT_MASK, // invocationCounter (so (counter & mask) == mask)
        (long) DEFAULT_MASK, // lowerLimit
        2000L, // upperLimit
        null, // expectedReturn
        true, // expectedMaskChange
        "increased", // expectLimitsUpdated
        true, // expectedInvocationCounterAfter
        null, // expectedFinalMask
        null), // 2. Mask match true – currentTime above lower limit (no increaseMask)
        new TestCase(3000L, null, (long) DEFAULT_MASK, 2000L, null, true, "unchanged", true, null, null), // 3. Mask match false – currentTime above upper limit (decreaseMask triggered)
        new TestCase(// currentTime
        8000L, // mask
        null, // invocationCounter (so (counter & mask) != mask)
        0L, // lowerLimit
        null, // upperLimit
        5000L, // expectedReturn
        false, // expectedMaskChange
        "decreased", // expectLimitsUpdated
        true, // expectedInvocationCounterAfter
        null, // expectedFinalMask
        null), // 4. Mask match false – currentTime below upper limit (no decreaseMask)
        new TestCase(4000L, null, 0L, null, 5000L, true, "unchanged", false, null, null), // 5. Mask match true – verify invocationCounter increment
        new TestCase(2500L, null, 7L, null, null, true, "unchanged", null, 8L, null), // 6. Mask match true – currentTime exactly at lower limit (no increaseMask)
        new TestCase(2000L, null, (long) DEFAULT_MASK, 2000L, 5000L, true, "unchanged", true, null, null), // 7. Mask match false – currentTime exactly at upper limit (no decreaseMask)
        new TestCase(5000L, null, 0L, null, 5000L, true, "unchanged", false, null, null), // 8. Mask is zero – maskMatch always true, increaseMask never triggered
        new TestCase(1500L, 0L, 0L, 2000L, null, true, "unchanged", true, null, null), // 9. Mask at maximum (0xffffffff) – maskMatch rarely true, decreaseMask triggered
        new TestCase(9000L, 0xffffffffL, 0L, null, 5000L, false, "decreased", true, null, null), // 10. InvocationCounter overflow – behavior across Long.MAX_VALUE boundary
        new TestCase(3000L, 0x1L, Long.MAX_VALUE - 1, null, null, true, "unchanged", true, Long.MIN_VALUE, null), // 11. Consecutive mask adjustments – increase then decrease restores original mask
        //    First step (increase)
        new TestCase(1000L, (long) DEFAULT_MASK, (long) DEFAULT_MASK, 2000L, null, true, "increased", true, null, ((long) DEFAULT_MASK) << MASK_DECREASE_RIGHT_SHIFT_COUNT), //    Second step (decrease) – will be executed in the same test method after the first step
        new TestCase(8000L, null, 0L, null, 5000L, false, "decreased", true, null, (long) DEFAULT_MASK));
    }

    /**
     * A very simple smoke test – the first call must be rejected because the
     *  lower‑limit for a mask match has not been reached yet.
     */
    @Test
    void smoke() {
        assertTrue(gate.isTooSoon(currentTime));
    }

    /**
     * Repeated calls that hit the mask should cause the mask to increase,
     *  eventually allowing a call to pass.
     */
    @Test
    void closelyRepeatedCallsShouldCauseMaskToIncrease() {
        // invoke exactly {@code DEFAULT_MASK} times – each should be “too soon”
        for (int i = 0; i < DEFAULT_MASK; i++) {
            assertTrue(gate.isTooSoon(currentTime), "iteration " + i);
        }
        // the next call should be allowed (returns false) and the mask must have grown
        assertFalse(gate.isTooSoon(currentTime));
        assertTrue(gate.getMask() > DEFAULT_MASK, () -> "expected mask to be larger than default after increase, but was " + gate.getMask());
    }

    /**
     * When calls are spaced out beyond the maximum delay threshold the mask
     *  should be decreased.
     */
    @Test
    void intermittentCallsShouldCauseMaskToDecrease() {
        // first call to establish a baseline mask
        assertTrue(gate.isTooSoon(currentTime));
        // advance time far enough to trigger a decrease
        currentTime += MAX_DELAY_THRESHOLD + 1;
        long maskBefore = gate.getMask();
        assertFalse(gate.isTooSoon(currentTime));
        assertTrue(gate.getMask() < maskBefore, () -> "expected mask to decrease, but was " + gate.getMask() + " (was " + maskBefore + ")");
    }

    /**
     * The mask can be reduced repeatedly until it reaches zero.
     */
//     @Test
//     void maskCanDropToZeroForInfrequentInvocations() {
//         long mask = DEFAULT_MASK;
//         // keep advancing time far beyond the max threshold to force successive decreases
//         while (mask > 0) {
//             currentTime += MAX_DELAY_THRESHOLD + 1;
//             assertFalse(gate.isTooSoon(currentTime));
//             long newMask = gate.getMask();
//             assertTrue(newMask <= mask, () -> "mask should never increase during decreases, expected ≤ " + mask + " but got " + newMask);
//             mask = newMask;
//         }
//         // after the loop the mask must be exactly zero
//         assertEquals(0, gate.getMask());
//         // further calls must still be allowed (i.e., isTooSoon returns false)
//         currentTime += MAX_DELAY_THRESHOLD + 1;
//         assertFalse(gate.isTooSoon(currentTime));
//     }

    /**
     * When the invocation rate matches the configured thresholds the mask should stay stable.
     */
//     @Test
//     void stableAtSteadyRate() {
//         // use thresholds that match the default mask size
//         long steadyMin = DEFAULT_MASK;
//         long steadyMax = DEFAULT_MASK * 2;
//         gate = new DefaultInvocationGate(steadyMin, steadyMax, currentTime);
//         // simulate a steady stream of calls spaced by 1 unit of time
//         for (int i = 0; i < 4 * steadyMin; i++) {
//             gate.isTooSoon(currentTime);
//             currentTime++;
//             assertEquals(DEFAULT_MASK, gate.getMask(), () -> "mask changed unexpectedly at iteration " + i);
//         }
//     }

    /**
     * Executes the JSON‑driven test cases.
     *
     * The method is deliberately verbose – each assertion is accompanied by a
     * message that explains which part of the scenario failed.  This makes
     * debugging easier when a test breaks.
     */
    @ParameterizedTest(name = "[{index}] currentTime={0}")
    @MethodSource("testCasesProvider")
    void jsonDrivenTests(TestCase tc) {
        // -----------------------------------------------------------------
        // 1. Prepare the gate's internal state according to the test case.
        // -----------------------------------------------------------------
        if (tc.mask != null) {
            setPrivateLong("mask", tc.mask);
        }
        if (tc.invocationCounter != null) {
            setPrivateLong("invocationCounter", tc.invocationCounter);
        }
        if (tc.lowerLimit != null) {
            setPrivateLong("lowerLimitForMaskMatch", tc.lowerLimit);
        }
        if (tc.upperLimit != null) {
            setPrivateLong("upperLimitForNoMaskMatch", tc.upperLimit);
        }
        // Capture pre‑call values for later comparison.
        long maskBefore = gate.getMask();
        long lowerBefore = getPrivateLong("lowerLimitForMaskMatch");
        long upperBefore = getPrivateLong("upperLimitForNoMaskMatch");
        long counterBefore = gate.getInvocationCounter();
        // -----------------------------------------------------------------
        // 2. Invoke the method under test.
        // -----------------------------------------------------------------
        boolean result = gate.isTooSoon(tc.currentTime);
        // -----------------------------------------------------------------
        // 3. Verify the returned boolean.
        // -----------------------------------------------------------------
        assertEquals(tc.expectedReturn, result, () -> "Unexpected return value for currentTime=" + tc.currentTime);
        // -----------------------------------------------------------------
        // 4. Verify mask change semantics.
        // -----------------------------------------------------------------
        long maskAfter = gate.getMask();
        switch(tc.expectedMaskChange) {
            case "increased":
                assertTrue(maskAfter > maskBefore, () -> "Mask was expected to increase (before=" + maskBefore + ", after=" + maskAfter + ")");
                break;
            case "decreased":
                assertTrue(maskAfter < maskBefore, () -> "Mask was expected to decrease (before=" + maskBefore + ", after=" + maskAfter + ")");
                break;
            case "unchanged":
                assertEquals(maskBefore, maskAfter, () -> "Mask was expected to stay unchanged (before=" + maskBefore + ", after=" + maskAfter + ")");
                break;
            default:
        }
        // -----------------------------------------------------------------
        // 5. Verify that updateLimits() was (or was not) called.
        //    The private limits are modified only inside updateLimits(), so we
        //    compare the before/after values.
        // -----------------------------------------------------------------
        if (tc.expectLimitsUpdated != null) {
            boolean limitsChanged = (lowerBefore != getPrivateLong("lowerLimitForMaskMatch")) || (upperBefore != getPrivateLong("upperLimitForNoMaskMatch"));
            assertEquals(tc.expectLimitsUpdated, limitsChanged, () -> "Expected limitsUpdated=" + tc.expectLimitsUpdated + " but was " + limitsChanged);
        }
        // -----------------------------------------------------------------
        // 6. Verify invocationCounter increment (if requested).
        // -----------------------------------------------------------------
        if (tc.expectedInvocationCounterAfter != null) {
            long counterAfter = gate.getInvocationCounter();
            assertEquals(tc.expectedInvocationCounterAfter, counterAfter, () -> "Invocation counter after call does not match expected value");
        }
        // -----------------------------------------------------------------
        // 7. Verify final mask (used by the consecutive adjustment scenario).
        // -----------------------------------------------------------------
        if (tc.expectedFinalMask != null) {
            assertEquals(tc.expectedFinalMask.longValue(), gate.getMask(), () -> "Final mask does not match expected value");
        }
        // -----------------------------------------------------------------
        // 8. Special handling for the overflow scenario: we need a second call
        //    to actually cause the wrap‑around.  The test case is designed so
        //    that the first call returns true; we perform a second immediate
        //    call and check the counter again.
        // -----------------------------------------------------------------
        if (tc.invocationCounter != null && tc.invocationCounter == Long.MAX_VALUE - 1) {
            // second call – same currentTime is fine
            boolean secondResult = gate.isTooSoon(tc.currentTime);
            assertEquals(false, secondResult, "Second call after overflow should return false (maskMatch becomes false)");
            long afterWrap = gate.getInvocationCounter();
            assertEquals(Long.MIN_VALUE, afterWrap, "Invocation counter should have wrapped to Long.MIN_VALUE");
        }
    }
}