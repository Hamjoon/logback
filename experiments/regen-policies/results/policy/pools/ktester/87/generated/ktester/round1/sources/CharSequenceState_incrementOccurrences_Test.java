package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharSequenceState_incrementOccurrences_Test {

    private CharSequenceState state;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        // occurrences defaults to 0
        state = new CharSequenceState('a');
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent.
        state = null;
    }

    /* Helper to set the private 'occurrences' field via reflection.         */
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

    // Helper methods that operate on a supplied instance (used in testCharFieldUnaffected)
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

    private static Stream<org.junit.jupiter.params.provider.Arguments> simpleIncrementProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(0, 1, 1), org.junit.jupiter.params.provider.Arguments.of(5, 1, 6), org.junit.jupiter.params.provider.Arguments.of(0, 3, 3), org.junit.jupiter.params.provider.Arguments.of(-3, 1, -2), org.junit.jupiter.params.provider.Arguments.of(Integer.MAX_VALUE - 1, 1, Integer.MAX_VALUE), org.junit.jupiter.params.provider.Arguments.of(Integer.MIN_VALUE, 1, Integer.MIN_VALUE + 1));
    }

    @Test
    @DisplayName("incrementOccurrences should increase occurrences by one")
    void testIncrementOnce() {
        // given
        assertEquals(1, state.occurrences, "Initial occurrences should be 1");
        // when
        state.incrementOccurrences();
        // then
        assertEquals(2, state.occurrences, "Occurrences should be incremented to 2");
    }

    @Test
    @DisplayName("incrementOccurrences should be cumulative")
    void testIncrementMultipleTimes() {
        // given
        assertEquals(1, state.occurrences, "Initial occurrences should be 1");
        // when
        // -> 2
        state.incrementOccurrences();
        // -> 3
        state.incrementOccurrences();
        // -> 4
        state.incrementOccurrences();
        // then
        assertEquals(4, state.occurrences, "Occurrences should reflect three increments (total 4)");
    }

    @Test
    @DisplayName("incrementOccurrences works for different characters")
    void testIncrementWithDifferentChar() {
        // given
        CharSequenceState otherState = new CharSequenceState('b');
        assertEquals(1, otherState.occurrences, "Initial occurrences for otherState should be 1");
        // when
        otherState.incrementOccurrences();
        // then
        assertEquals(2, otherState.occurrences, "Occurrences for otherState should be incremented to 2");
        // Ensure original state remains unchanged
        assertEquals(1, state.occurrences, "Original state occurrences should still be 1");
    }

    /* 1. Normal Increment – freshly created instance (occurrences == 0).   */
    @Test
    @DisplayName("Normal Increment: first call increases occurrences from 0 to 1")
    void testNormalIncrement() {
        // given
        assertEquals(0, getOccurrences(), "New instance should start with occurrences = 0");
        // when
        state.incrementOccurrences();
        // then
        assertEquals(1, getOccurrences(), "Occurrences should be incremented to 1");
    }

    /* 2. Increment From Non‑Zero (set to 5, expect 6).                       */
    @Test
    @DisplayName("Increment From Non‑Zero: 5 -> 6")
    void testIncrementFromNonZero() {
        setOccurrences(5);
        assertEquals(5, getOccurrences(), "Pre‑condition: occurrences set to 5");
        state.incrementOccurrences();
        assertEquals(6, getOccurrences(), "Occurrences should become 6 after increment");
    }

    /* 3. Multiple Calls – three increments from 0 should yield 3.          */
    @Test
    @DisplayName("Multiple Calls: three consecutive increments result in 3")
    void testMultipleCalls() {
        assertEquals(0, getOccurrences(), "Start at 0");
        // 1
        state.incrementOccurrences();
        // 2
        state.incrementOccurrences();
        // 3
        state.incrementOccurrences();
        assertEquals(3, getOccurrences(), "After three increments occurrences should be 3");
    }

    /* 4. Overflow Increment – Integer.MAX_VALUE -> Integer.MIN_VALUE.       */
    @Test
    @DisplayName("Overflow Increment: MAX_VALUE wraps to MIN_VALUE")
    void testOverflowIncrement() {
        setOccurrences(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, getOccurrences(), "Pre‑condition: occurrences = MAX_VALUE");
        state.incrementOccurrences();
        assertEquals(Integer.MIN_VALUE, getOccurrences(), "Incrementing MAX_VALUE should wrap to MIN_VALUE due to overflow");
    }

    /* 5. Increment From Negative – -3 -> -2.                               */
    @Test
    @DisplayName("Increment From Negative: -3 -> -2")
    void testIncrementFromNegative() {
        setOccurrences(-3);
        assertEquals(-3, getOccurrences(), "Pre‑condition: occurrences = -3");
        state.incrementOccurrences();
        assertEquals(-2, getOccurrences(), "Occurrences should become -2");
    }

    /* 6. Increment To Max Value – (MAX_VALUE-1) -> MAX_VALUE.               */
    @Test
    @DisplayName("Increment To Max Value: (MAX_VALUE-1) -> MAX_VALUE")
    void testIncrementToMaxValue() {
        setOccurrences(Integer.MAX_VALUE - 1);
        assertEquals(Integer.MAX_VALUE - 1, getOccurrences(), "Pre‑condition: occurrences = MAX_VALUE - 1");
        state.incrementOccurrences();
        assertEquals(Integer.MAX_VALUE, getOccurrences(), "Occurrences should become MAX_VALUE");
    }

    /* 7. Increment From Min Value – MIN_VALUE -> MIN_VALUE + 1.               */
    @Test
    @DisplayName("Increment From Min Value: MIN_VALUE -> MIN_VALUE + 1")
    void testIncrementFromMinValue() {
        setOccurrences(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, getOccurrences(), "Pre‑condition: occurrences = MIN_VALUE");
        state.incrementOccurrences();
        assertEquals(Integer.MIN_VALUE + 1, getOccurrences(), "Occurrences should become MIN_VALUE + 1");
    }

    /* 8. No Side‑Effect on Char Field – ensure 'c' stays unchanged.          */
    @Test
    @DisplayName("No Side‑Effect on Char Field: char remains 'z' after increment")
    void testCharFieldUnaffected() {
        // Create a new instance with char 'z'
        CharSequenceState other = new CharSequenceState('z');
        // Verify initial state
        assertEquals('z', getCharFieldFrom(other), "Char field should be 'z' initially");
        assertEquals(0, getOccurrencesFrom(other), "Occurrences should start at 0");
        // Increment
        other.incrementOccurrences();
        // Verify both fields
        assertEquals('z', getCharFieldFrom(other), "Char field must stay unchanged");
        assertEquals(1, getOccurrencesFrom(other), "Occurrences should be incremented to 1");
    }

    /* 9. Large Repetitive Increment – 1,000 increments.                     */
    @Test
    @DisplayName("Large Repetitive Increment: 1,000 calls result in 1,000")
    void testLargeRepetitiveIncrement() {
        final int repetitions = 1_000;
        for (int i = 0; i < repetitions; i++) {
            state.incrementOccurrences();
        }
        assertEquals(repetitions, getOccurrences(), "After 1,000 increments occurrences should equal 1,000");
    }

    /* 10. Increment After Arbitrary Positive Value – 123,456 -> 123,457.     */
    @Test
    @DisplayName("Increment After Arbitrary Positive Value: 123,456 -> 123,457")
    void testIncrementAfterArbitraryPositive() {
        setOccurrences(123_456);
        assertEquals(123_456, getOccurrences(), "Pre‑condition: occurrences = 123,456");
        state.incrementOccurrences();
        assertEquals(123_457, getOccurrences(), "Occurrences should become 123,457");
    }

    /* Optional: Parameterized test covering several simple scenarios.       */
    @ParameterizedTest(name = "{index} => start={0}, increments={1}, expected={2}")
    @MethodSource("simpleIncrementProvider")
    @DisplayName("Parameterized Increment Scenarios")
    void testParameterizedIncrements(int start, int increments, int expected) {
        setOccurrences(start);
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        assertEquals(expected, getOccurrences(), () -> "Starting at " + start + " with " + increments + " increments should result in " + expected);
    }
}
