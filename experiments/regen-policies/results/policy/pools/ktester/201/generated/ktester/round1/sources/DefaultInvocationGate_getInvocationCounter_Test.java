package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultInvocationGate_getInvocationCounter_Test {

    private static final long MIN_DELAY_THRESHOLD = 4L;

    private static final long MAX_DELAY_THRESHOLD = 8L;

    private DefaultInvocationGate gate;

    private long currentTime;

    @BeforeEach
    void setupBeforeEach() {
        // start each test from a clean state
        currentTime = 0L;
        gate = new DefaultInvocationGate(MIN_DELAY_THRESHOLD, MAX_DELAY_THRESHOLD, currentTime);
    }

    /**
     * Supplies the test data for {@link #getInvocationCounterReturnsReflectedValue(long, String)}.
     *
     * @return a stream of arguments: the long value to set and a description
     */
    private static Stream<Arguments> invocationCounterValuesProvider() {
        return Stream.of(Arguments.of(0L, "Zero (default)"), Arguments.of(42L, "Positive value"), Arguments.of(-15L, "Negative value"), Arguments.of(Long.MAX_VALUE, "Maximum long value"), Arguments.of(Long.MIN_VALUE, "Minimum long value"));
    }

    @Test
    void invocationCounterStartsAtZero() {
        assertEquals(0L, gate.getInvocationCounter(), "A newly created DefaultInvocationGate must have an invocation counter of zero");
    }

    @Test
    void invocationCounterIncrementsOnEachIsTooSoonCall() {
        // first call – should be “too soon” because we are at time 0
        assertTrue(gate.isTooSoon(currentTime));
        assertEquals(1L, gate.getInvocationCounter(), "Counter should be 1 after the first isTooSoon call");
        // second call – still “too soon” (same timestamp)
        assertTrue(gate.isTooSoon(currentTime));
        assertEquals(2L, gate.getInvocationCounter(), "Counter should be 2 after the second isTooSoon call");
        // move forward beyond the max delay threshold – call should return false
        currentTime += MAX_DELAY_THRESHOLD + 1;
        assertFalse(gate.isTooSoon(currentTime));
        assertEquals(3L, gate.getInvocationCounter(), "Counter should be 3 after a third isTooSoon call, even if it returns false");
    }

    @Test
    void invocationCounterReflectsMultipleCallsWithVaryingDelays() {
        // perform a series of calls with alternating “too soon” and “not too soon”
        for (int i = 0; i < 5; i++) {
            // “too soon” call
            assertTrue(gate.isTooSoon(currentTime));
            // advance time just enough to stay within the min‑delay window
            currentTime += MIN_DELAY_THRESHOLD / 2;
        }
        // now jump far enough forward so the gate is not “too soon”
        currentTime += MAX_DELAY_THRESHOLD + 10;
        assertFalse(gate.isTooSoon(currentTime));
        // total calls made = 6
        assertEquals(6L, gate.getInvocationCounter(), "Counter should equal the total number of isTooSoon invocations performed");
    }

    /**
     * Parameterised test that sets the private {@code invocationCounter}
     * field to a variety of values using reflection and then verifies that
     * {@link DefaultInvocationGate#getInvocationCounter()} returns the same value.
     *
     * @param value the value to set via reflection
     * @param description a short description for the test case (used in the display name)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("invocationCounterValuesProvider")
    void getInvocationCounterReturnsReflectedValue(long value, String description) throws Exception {
        // Use reflection to overwrite the private field
        Field counterField = DefaultInvocationGate.class.getDeclaredField("invocationCounter");
        counterField.setAccessible(true);
        counterField.setLong(gate, value);
        // Verify that the public getter returns exactly the value we injected
        assertEquals(value, gate.getInvocationCounter(), "Getter should return the value set via reflection: " + description);
    }
}