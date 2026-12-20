package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class DefaultInvocationGate_getInvocationCounter_Test {

    private static final long MIN_DELAY_THRESHOLD = 4L;

    private static final long MAX_DELAY_THRESHOLD = 8L;

    private DefaultInvocationGate gate;

    private long currentTime;

    @BeforeEach
    void setupBeforeEach() {
        // start each test with a fresh gate and a deterministic time base
        currentTime = 0L;
        gate = new DefaultInvocationGate(MIN_DELAY_THRESHOLD, MAX_DELAY_THRESHOLD, currentTime);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – not strictly required but keeps the pattern clear
        gate = null;
    }

    /**
     * Helper that uses reflection to set the private {@code invocationCounter}.
     */
    private void setInvocationCounterViaReflection(DefaultInvocationGate target, long value) {
        try {
            Field field = DefaultInvocationGate.class.getDeclaredField("invocationCounter");
            field.setAccessible(true);
            field.setLong(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while setting invocationCounter: " + e.getMessage());
        }
    }

    @Test
    void initialInvocationCounterIsZero() {
        assertEquals(0L, gate.getInvocationCounter(), "A newly created DefaultInvocationGate must start with an invocation counter of 0");
    }

    @Test
    void invocationCounterIncrementsWithEachCall() {
        final int calls = 7;
        for (int i = 0; i < calls; i++) {
            // The exact return value of isTooSoon is irrelevant for this test;
            // we only care that the method is invoked.
            gate.isTooSoon(currentTime);
        }
        assertEquals(calls, gate.getInvocationCounter(), "Invocation counter should reflect the number of isTooSoon calls made");
    }

    @Test
    void invocationCounterContinuesToGrowAcrossMixedResults() {
        // First, a series of calls that are expected to be "too soon"
        for (int i = 0; i < 3; i++) {
            assertTrue(gate.isTooSoon(currentTime), "Expected too‑soon on initial calls");
        }
        // Advance time far enough to make the gate permissive
        currentTime += MAX_DELAY_THRESHOLD + 1;
        for (int i = 0; i < 2; i++) {
            assertFalse(gate.isTooSoon(currentTime), "Expected not‑too‑soon after sufficient delay");
        }
        // Total calls = 5
        assertEquals(5L, gate.getInvocationCounter(), "Counter must include both true and false outcomes of isTooSoon");
    }

    @Test
    @DisplayName("When a new DefaultInvocationGate instance is created, the invocationCounter should be initialized to 0.")
    void defaultInvocationCounterShouldBeZeroOnCreation() {
        // The gate is already created in @BeforeEach, so we just verify the getter.
        assertEquals(0L, gate.getInvocationCounter(), "Newly constructed gate must report an invocation counter of 0");
    }

    @Test
    @DisplayName("Reflection set to 42 should be returned unchanged by getInvocationCounter()")
    void getInvocationCounterReturnsValueSetTo42() {
        setInvocationCounterViaReflection(gate, 42L);
        assertEquals(42L, gate.getInvocationCounter(), "Getter must return the exact value (42) that was set via reflection");
    }

    @Test
    @DisplayName("Reflection set to -1 should be returned unchanged by getInvocationCounter()")
    void getInvocationCounterReturnsNegativeValue() {
        setInvocationCounterViaReflection(gate, -1L);
        assertEquals(-1L, gate.getInvocationCounter(), "Getter must return the exact negative value (-1) that was set via reflection");
    }

    @Test
    @DisplayName("After setting to 500 then to 1000 via reflection, the final value should be 1000")
    void getInvocationCounterReflectsLatestManualSet() {
        setInvocationCounterViaReflection(gate, 500L);
        // verify intermediate state just to be explicit
        assertEquals(500L, gate.getInvocationCounter(), "Intermediate value after first reflection set should be 500");
        setInvocationCounterViaReflection(gate, 1000L);
        assertEquals(1000L, gate.getInvocationCounter(), "Final value after second reflection set should be 1000");
    }

    @Test
    @DisplayName("Resetting a non‑zero counter back to 0 via reflection should yield 0")
    void getInvocationCounterCanBeResetToZero() {
        setInvocationCounterViaReflection(gate, 123L);
        assertEquals(123L, gate.getInvocationCounter(), "Initial manual set should be reflected");
        setInvocationCounterViaReflection(gate, 0L);
        assertEquals(0L, gate.getInvocationCounter(), "After resetting to 0, getter must return 0");
    }
}
