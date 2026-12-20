package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class SimpleInvocationGate_isTooSoon_Test {

    private SimpleInvocationGate gate;

    private Duration increment;

    @BeforeEach
    void setupBeforeEach() {
        // Use a small, deterministic increment so the tests run quickly.
        // 1 second
        increment = new Duration(1_000L);
        gate = new SimpleInvocationGate(increment);
    }

    /**
     * Helper that forces a (possibly final) field to a new value via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param newValue  the value to set
     */
    private static void setFieldViaReflection(Object target, String fieldName, Object newValue) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            // Directly set the new value; for instance fields this works even if the field is final.
            field.set(target, newValue);
        } catch (Throwable e) {
            throw new RuntimeException("Failed to set field via reflection", e);
        }
    }

    @Test
    void isTooSoon_returnsFalseWhenCurrentTimeIsMinusOne() {
        // Given
        long currentTime = -1L;
        // When
        boolean result = gate.isTooSoon(currentTime);
        // Then
        assertFalse(result, "When currentTime == -1 the gate must never be 'too soon'.");
    }

    @Test
    void firstCallReturnsFalseSubsequentCallsWithinIncrementReturnTrue() {
        // Given
        // equal to the initial atomicNext (0)
        long firstCall = 0L;
        // When – first invocation
        boolean firstResult = gate.isTooSoon(firstCall);
        // Then – first call should allow the invocation (not too soon)
        assertFalse(firstResult, "First call at time >= atomicNext should return false.");
        // When – second invocation with a time still inside the increment window
        long secondCall = firstCall + (increment.getMilliseconds() / 2);
        boolean secondResult = gate.isTooSoon(secondCall);
        // Then – second call should be blocked (too soon)
        assertTrue(secondResult, "Second call within the increment period should return true.");
    }

    @Test
    void callAfterIncrementPeriodReturnsFalseAgain() {
        // Given – first call to move the internal window forward
        long firstCall = 0L;
        assertFalse(gate.isTooSoon(firstCall), "First call must return false.");
        // When – time has advanced beyond the increment window
        long afterWindow = firstCall + increment.getMilliseconds() + 1L;
        boolean result = gate.isTooSoon(afterWindow);
        // Then – should be allowed again (not too soon)
        assertFalse(result, "Call after the increment period should return false.");
    }

    @Test
    void isTooSoon_throwsNPE_whenIncrementIsNull() {
        // Arrange: replace the final `increment` field with null.
        setFieldViaReflection(gate, "increment", null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> gate.isTooSoon(12_345L), "When increment is null, isTooSoon should throw NPE due to increment.getMilliseconds()");
    }

    @Test
    void isTooSoon_throwsNPE_whenAtomicNextIsNull() {
        // Arrange: replace the atomicNext field with null.
        setFieldViaReflection(gate, "atomicNext", null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> gate.isTooSoon(12_345L), "When atomicNext is null, isTooSoon should throw NPE when atomicNext.get() is called");
    }
}
