package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SimpleInvocationGate_isTooSoon_Test{

    private SimpleInvocationGate gate;
    private static final long INCREMENT_MILLIS = 1_000L; // 1 second

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a deterministic increment so the behaviour is predictable
        Duration increment = new Duration(INCREMENT_MILLIS);
        gate = new SimpleInvocationGate(increment);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global teardown required
    }

    @Test
    void returnsFalseWhenCurrentTimeIsMinusOne() {
        assertFalse(gate.isTooSoon(-1L), "When currentTime == -1 the gate must allow the call");
    }

    @Test
    void firstCallWhenTimeIsNowReturnsFalseAndSetsNext() {
        long now = System.currentTimeMillis();
        // First call should succeed (return false) because atomicNext starts at 0
        assertFalse(gate.isTooSoon(now), "First invocation should not be considered 'too soon'");

        // A second call with the same timestamp should now be within the increment window
        assertTrue(gate.isTooSoon(now), "Subsequent call within the increment should be 'too soon'");
    }

    @Test
    void callAfterIncrementWindowHasPassedReturnsFalseAgain() {
        long start = 0L; // use a fixed start time for reproducibility
        // First call – allowed
        assertFalse(gate.isTooSoon(start), "First call should be allowed");

        // Still within the window – blocked
        assertTrue(gate.isTooSoon(start), "Second call within the window should be blocked");

        // Move time forward beyond the previously set next time (start + increment)
        long later = start + INCREMENT_MILLIS + 1;
        assertFalse(gate.isTooSoon(later), "Call after the increment window should be allowed again");
    }

    @Test
    void multipleSequentialCallsRespectIncrement() {
        long t = 0L;

        // 1st call – allowed
        assertFalse(gate.isTooSoon(t));

        // 2nd call – blocked
        assertTrue(gate.isTooSoon(t));

        // 3rd call – still blocked because we haven't moved forward
        assertTrue(gate.isTooSoon(t));

        // Advance just 1 ms beyond the previous next (t + increment + 1)
        long t2 = t + INCREMENT_MILLIS + 1;
        assertFalse(gate.isTooSoon(t2), "After the window passes, the gate should allow again");

        // Immediate repeat should be blocked again
        assertTrue(gate.isTooSoon(t2));
    }
}