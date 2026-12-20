package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class DefaultInvocationGate_getInvocationCounter_Test {

    /**
     * Gate instance used in the tests
     */
    private DefaultInvocationGate gate;

    /**
     * Common thresholds used for the gate
     */
    private static final long MIN_DELAY_THRESHOLD = 4L;

    private static final long MAX_DELAY_THRESHOLD = 8L;

    private static final long INITIAL_TIME = 0L;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh gate before each test so that the internal counter starts at 0
        gate = new DefaultInvocationGate(MIN_DELAY_THRESHOLD, MAX_DELAY_THRESHOLD, INITIAL_TIME);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        gate = null;
    }

    @Test
    void getInvocationCounter_initiallyZero() {
        // GIVEN a newly created gate (handled in @BeforeEach)
        // WHEN we read the invocation counter
        long counter = gate.getInvocationCounter();
        // THEN it must be zero
        assertEquals(0L, counter, "Invocation counter should be zero for a fresh gate");
    }

    @Test
    void getInvocationCounter_incrementsWhenIsTooSoonReturnsTrue() {
        // GIVEN a gate that will consider the call "too soon"
        // (currentTime is less than lowerLimitForMaskMatch, which is true for INITIAL_TIME)
        long currentTime = INITIAL_TIME;
        // WHEN we invoke isTooSoon several times
        int calls = 5;
        for (int i = 0; i < calls; i++) {
            gate.isTooSoon(currentTime);
        }
        // THEN the counter must reflect the number of invocations
        assertEquals(calls, gate.getInvocationCounter(), "Invocation counter should increase with each call to isTooSoon");
    }

    @Test
    void getInvocationCounter_incrementsWhenIsTooSoonReturnsFalse() {
        // GIVEN a gate that will *not* be "too soon" after we advance time beyond the upper limit
        // ensures false
        long currentTime = INITIAL_TIME + MAX_DELAY_THRESHOLD + 1;
        // WHEN we call isTooSoon once (expected to return false)
        boolean result = gate.isTooSoon(currentTime);
        // THEN the result must be false and the counter must still have been incremented
        assertFalse(result, "isTooSoon should return false for a time beyond the upper limit");
        assertEquals(1L, gate.getInvocationCounter(), "Invocation counter should still be incremented even when isTooSoon returns false");
    }

    @Test
    void getInvocationCounter_multipleMixedCalls() {
        // GIVEN a mixture of "too soon" and "not too soon" calls
        long time = INITIAL_TIME;
        int tooSoonCalls = 3;
        int notTooSoonCalls = 2;
        // first, a few calls that are too soon
        for (int i = 0; i < tooSoonCalls; i++) {
            // still within lower limit
            gate.isTooSoon(time);
        }
        // advance time beyond the upper limit so subsequent calls are not too soon
        time += MAX_DELAY_THRESHOLD + 1;
        for (int i = 0; i < notTooSoonCalls; i++) {
            gate.isTooSoon(time);
        }
        // THEN the counter must equal the total number of invocations
        assertEquals(tooSoonCalls + notTooSoonCalls, gate.getInvocationCounter(), "Invocation counter must reflect all calls regardless of their boolean result");
    }

    /**
     * Verify that {@code getInvocationCounter()} returns the value that was
     * manually injected into the private {@code invocationCounter} field via reflection.
     *
     * @param injectedValue the value to set via reflection and later expect from the getter
     */
    @ParameterizedTest(name = "invocationCounter set to {0} via reflection should be returned")
    @CsvSource({ "42", "100" })
    void getInvocationCounter_reflectionSetsValue(long injectedValue) throws Exception {
        // GIVEN a gate whose private field `invocationCounter` is forced to `injectedValue`
        Field counterField = DefaultInvocationGate.class.getDeclaredField("invocationCounter");
        counterField.setAccessible(true);
        counterField.setLong(gate, injectedValue);
        // WHEN we call the public getter
        long actual = gate.getInvocationCounter();
        // THEN the returned value must match the injected one
        assertEquals(injectedValue, actual, "Getter should return the value that was set via reflection");
    }
}
