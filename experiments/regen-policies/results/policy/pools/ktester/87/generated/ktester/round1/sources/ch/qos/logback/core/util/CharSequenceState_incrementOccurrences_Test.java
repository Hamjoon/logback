package ch.qos.logback.core.util;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link CharSequenceState#incrementOccurrences()}.
 *
 * The tests use reflection to access the package‑private fields of
 * {@code CharSequenceState} (the character {@code c} and the counter
 * {@code occurrences}) because they are deliberately not exposed via
 * getters in the production class.
 */
@ExtendWith(MockitoExtension.class)
class CharSequenceState_incrementOccurrences_Test {

    private CharSequenceState state;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh instance for each test; occurrences starts at 0
        state = new CharSequenceState('a');
    }

    @AfterEach
    void teardownAfterEach() {
        state = null;
    }

    /* --------------------------------------------------------------------- *
     * Reflection helpers to read / write the private fields of CharSequenceState
     * --------------------------------------------------------------------- */
    private void setOccurrences(int value) {
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            occField.setInt(state, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private int getOccurrences() {
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            return occField.getInt(state);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private char getCharField() {
        try {
            Field cField = CharSequenceState.class.getDeclaredField("c");
            cField.setAccessible(true);
            return cField.getChar(state);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private int getOccurrencesFrom(CharSequenceState instance) {
        try {
            Field occField = CharSequenceState.class.getDeclaredField("occurrences");
            occField.setAccessible(true);
            return occField.getInt(instance);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private char getCharFieldFrom(CharSequenceState instance) {
        try {
            Field cField = CharSequenceState.class.getDeclaredField("c");
            cField.setAccessible(true);
            return cField.getChar(instance);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> simpleIncrementProvider() {
        return Stream.of(
                Arguments.of(0, 1, 1),
                Arguments.of(5, 1, 6),
                Arguments.of(0, 3, 3),
                Arguments.of(-3, 1, -2),
                Arguments.of(Integer.MAX_VALUE - 1, 1, Integer.MAX_VALUE),
                Arguments.of(Integer.MIN_VALUE, 1, Integer.MIN_VALUE + 1)
        );
    }

    /* --------------------------------------------------------------------- *
     * Test cases
     * --------------------------------------------------------------------- */

    @Test
    @DisplayName("incrementOccurrences should increase occurrences by one")
    void testIncrementOnce() {
        assertEquals(0, getOccurrences(), "Initial occurrences should be 0");
        state.incrementOccurrences();
        assertEquals(1, getOccurrences(), "Occurrences should be incremented to 1");
    }

    @Test
    @DisplayName("incrementOccurrences should be cumulative")
    void testIncrementMultipleTimes() {
        assertEquals(0, getOccurrences(), "Initial occurrences should be 0");
        state.incrementOccurrences();
        state.incrementOccurrences();
        state.incrementOccurrences();
        assertEquals(3, getOccurrences(), "Occurrences should reflect three increments (total 3)");
    }

    @Test
    @DisplayName("incrementOccurrences works for different characters")
    void testIncrementWithDifferentChar() {
        CharSequenceState otherState = new CharSequenceState('b');
        assertEquals(0, getOccurrencesFrom(otherState), "Initial occurrences for otherState should be 0");
        otherState.incrementOccurrences();
        assertEquals(1, getOccurrencesFrom(otherState), "Occurrences for otherState should be incremented to 1");
        // Ensure original state remains unchanged
        assertEquals(0, getOccurrences(), "Original state occurrences should still be 0");
    }

    @Test
    @DisplayName("Normal Increment: first call increases occurrences from 0 to 1")
    void testNormalIncrement() {
        assertEquals(0, getOccurrences(), "New instance should start with occurrences = 0");
        state.incrementOccurrences();
        assertEquals(1, getOccurrences(), "Occurrences should be incremented to 1");
    }

    @Test
    @DisplayName("Increment From Non‑Zero: 5 -> 6")
    void testIncrementFromNonZero() {
        setOccurrences(5);
        assertEquals(5, getOccurrences(), "Pre‑condition: occurrences set to 5");
        state.incrementOccurrences();
        assertEquals(6, getOccurrences(), "Occurrences should become 6 after increment");
    }

    @Test
    @DisplayName("Multiple Calls: three consecutive increments result in 3")
    void testMultipleCalls() {
        assertEquals(0, getOccurrences(), "Start at 0");
        state.incrementOccurrences();
        state.incrementOccurrences();
        state.incrementOccurrences();
        assertEquals(3, getOccurrences(), "After three increments occurrences should be 3");
    }

    @Test
    @DisplayName("Overflow Increment: MAX_VALUE wraps to MIN_VALUE")
    void testOverflowIncrement() {
        setOccurrences(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, getOccurrences(), "Pre‑condition: occurrences = MAX_VALUE");
        state.incrementOccurrences();
        assertEquals(Integer.MIN_VALUE, getOccurrences(), "Incrementing MAX_VALUE should wrap to MIN_VALUE due to overflow");
    }

    @Test
    @DisplayName("Increment From Negative: -3 -> -2")
    void testIncrementFromNegative() {
        setOccurrences(-3);
        assertEquals(-3, getOccurrences(), "Pre‑condition: occurrences = -3");
        state.incrementOccurrences();
        assertEquals(-2, getOccurrences(), "Occurrences should become -2");
    }

    @Test
    @DisplayName("Increment To Max Value: (MAX_VALUE-1) -> MAX_VALUE")
    void testIncrementToMaxValue() {
        setOccurrences(Integer.MAX_VALUE - 1);
        assertEquals(Integer.MAX_VALUE - 1, getOccurrences(), "Pre‑condition: occurrences = MAX_VALUE - 1");
        state.incrementOccurrences();
        assertEquals(Integer.MAX_VALUE, getOccurrences(), "Occurrences should become MAX_VALUE");
    }

    @Test
    @DisplayName("Increment From Min Value: MIN_VALUE -> MIN_VALUE + 1")
    void testIncrementFromMinValue() {
        setOccurrences(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, getOccurrences(), "Pre‑condition: occurrences = MIN_VALUE");
        state.incrementOccurrences();
        assertEquals(Integer.MIN_VALUE + 1, getOccurrences(), "Occurrences should become MIN_VALUE + 1");
    }

    @Test
    @DisplayName("No Side‑Effect on Char Field: char remains 'z' after increment")
    void testCharFieldUnaffected() {
        CharSequenceState other = new CharSequenceState('z');
        assertEquals('z', getCharFieldFrom(other), "Char field should be 'z' initially");
        assertEquals(0, getOccurrencesFrom(other), "Occurrences should start at 0");
        other.incrementOccurrences();
        assertEquals('z', getCharFieldFrom(other), "Char field must stay unchanged");
        assertEquals(1, getOccurrencesFrom(other), "Occurrences should be incremented to 1");
    }

    @Test
    @DisplayName("Large Repetitive Increment: 1,000 calls result in 1,000")
    void testLargeRepetitiveIncrement() {
        final int repetitions = 1_000;
        for (int i = 0; i < repetitions; i++) {
            state.incrementOccurrences();
        }
        assertEquals(repetitions, getOccurrences(), "After 1,000 increments occurrences should equal 1,000");
    }

    @Test
    @DisplayName("Increment After Arbitrary Positive Value: 123,456 -> 123,457")
    void testIncrementAfterArbitraryPositive() {
        setOccurrences(123_456);
        assertEquals(123_456, getOccurrences(), "Pre‑condition: occurrences = 123,456");
        state.incrementOccurrences();
        assertEquals(123_457, getOccurrences(), "Occurrences should become 123,457");
    }

    @ParameterizedTest(name = "{index} => start={0}, increments={1}, expected={2}")
    @MethodSource("simpleIncrementProvider")
    @DisplayName("Parameterized Increment Scenarios")
    void testParameterizedIncrements(int start, int increments, int expected) {
        setOccurrences(start);
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        assertEquals(expected, getOccurrences(),
                () -> "Starting at " + start + " with " + increments + " increments should result in " + expected);
    }
}