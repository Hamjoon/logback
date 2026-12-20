package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CharSequenceState_incrementOccurrences_Test {

    // Instance under test
    private CharSequenceState state;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh CharSequenceState before each test.
        // The constructor sets occurrences to 1, which is the expected baseline.
        state = new CharSequenceState('x');
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps garbage collection and ensures no test leakage.
        state = null;
    }

    @Test
    @DisplayName("incrementOccurrences should increase occurrences by one")
    void shouldIncrementOnce() {
        // given
        // baseline is 1
        int initial = state.occurrences;
        // when
        state.incrementOccurrences();
        // then
        assertEquals(initial + 1, state.occurrences, "occurrences should be incremented by exactly one");
    }

    @Test
    @DisplayName("incrementOccurrences called multiple times should accumulate correctly")
    void shouldIncrementMultipleTimes() {
        // given
        // 1
        int initial = state.occurrences;
        // when
        int increments = 5;
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        // then
        assertEquals(initial + increments, state.occurrences, "occurrences should reflect the total number of increments performed");
    }

    @Test
    @DisplayName("incrementOccurrences does not affect the stored character")
    void shouldNotChangeCharacter() {
        // given
        char expectedChar = state.c;
        // when
        state.incrementOccurrences();
        // then
        assertEquals(expectedChar, state.c, "The character stored in CharSequenceState must remain unchanged after increment");
    }

    /**
     * Verifies that {@code incrementOccurrences()} correctly updates the
     * {@code occurrences} field for a wide range of initial values,
     * including negative numbers, zero, normal positive numbers,
     * and the integer boundaries.
     *
     * The test also asserts that the stored character {@code c}
     * remains unchanged after the increment.
     */
    @ParameterizedTest(name = "[{index}] initial={0} → expected={1}")
    @CsvSource({ // default start (0) -> 1
    "0, 1", // normal positive start
    "5, 6", // negative start
    "-1, 0", // lower bound (no overflow)
    // Integer.MIN_VALUE -> MIN_VALUE+1
    "-2147483648, -2147483647", // just below overflow
    // Integer.MAX_VALUE - 1 -> MAX_VALUE
    "2147483646, 2147483647", // overflow case
    // Integer.MAX_VALUE -> Integer.MIN_VALUE
    "2147483647, -2147483648" })
    @DisplayName("incrementOccurrences updates occurrences correctly for various initial values")
    void shouldIncrementFromVariousInitialValues(int initial, int expected) throws Exception {
        // -----------------------------------------------------------------
        // Arrange – set the private 'occurrences' field to the desired start
        // -----------------------------------------------------------------
        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        occField.setAccessible(true);
        occField.setInt(state, initial);
        // capture for later verification
        char originalChar = state.c;
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        state.incrementOccurrences();
        // -----------------------------------------------------------------
        // Assert – occurrences updated as expected and 'c' unchanged
        // -----------------------------------------------------------------
        assertEquals(expected, state.occurrences, () -> "Expected occurrences to be " + expected + " after incrementing from " + initial);
        assertEquals(originalChar, state.c, "The character field 'c' must remain unchanged after increment");
    }

    @Test
    @DisplayName("Each instance maintains its own occurrences and character")
    void shouldMaintainIsolationBetweenInstances() throws Exception {
        // Create two distinct instances with different characters
        CharSequenceState stateA = new CharSequenceState('a');
        CharSequenceState stateB = new CharSequenceState('b');
        // Set different initial occurrences via reflection
        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        occField.setAccessible(true);
        occField.setInt(stateA, 3);
        occField.setInt(stateB, 7);
        // Increment each once
        stateA.incrementOccurrences();
        stateB.incrementOccurrences();
        // Verify each instance reflects its own increment only
        assertEquals(4, stateA.occurrences, "Instance A should have occurrences = 4");
        assertEquals(8, stateB.occurrences, "Instance B should have occurrences = 8");
        // Verify characters are untouched and distinct
        assertEquals('a', stateA.c, "Instance A character should remain 'a'");
        assertEquals('b', stateB.c, "Instance B character should remain 'b'");
    }

    @Test
    @DisplayName("Calling incrementOccurrences on a null reference throws NullPointerException")
    void shouldThrowNPEWhenStateIsNull() {
        CharSequenceState nullState = null;
        assertThrows(NullPointerException.class, () -> nullState.incrementOccurrences(), "Invoking incrementOccurrences on null should raise NullPointerException");
    }

    @Test
    @DisplayName("incrementOccurrences never throws an exception for any int value")
    void shouldNeverThrowExceptionForAnyInitialValue() throws Exception {
        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        occField.setAccessible(true);
        int[] testValues = { -1, 0, 1, Integer.MIN_VALUE, Integer.MAX_VALUE - 1, Integer.MAX_VALUE };
        for (int initial : testValues) {
            occField.setInt(state, initial);
            assertDoesNotThrow(() -> state.incrementOccurrences(), "incrementOccurrences should not throw for initial value: " + initial);
        }
    }
}
