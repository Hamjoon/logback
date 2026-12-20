package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;

class CharSequenceState_incrementOccurrences_Test {

    /**
     * Instance under test, created before each test method.
     */
    private CharSequenceState state;

    /**
     * Reflection handles for the private fields.
     */
    private static Field occurrencesField;

    private static Field cField;

    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        // Obtain references to the fields once; they are package‑private, so we can access them.
        occurrencesField = CharSequenceState.class.getDeclaredField("occurrences");
        occurrencesField.setAccessible(true);
        cField = CharSequenceState.class.getDeclaredField("c");
        cField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the CharSequenceState with a sample character.
        state = new CharSequenceState('x');
        // No need to modify the fields here – the constructor already sets them to the expected baseline.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        state = null;
    }

    @AfterAll
    static void cleanReflection() {
        // Not strictly necessary, but clears the accessible flag for good hygiene.
        occurrencesField.setAccessible(false);
        cField.setAccessible(false);
    }

    @Test
    @DisplayName("incrementOccurrences() should increase occurrences from initial value")
    void shouldIncrementOnce() {
        // given
        assertEquals(1, state.occurrences, "Initial occurrences should be 1");
        // when
        state.incrementOccurrences();
        // then
        assertEquals(2, state.occurrences, "Occurrences should be incremented to 2");
    }

    @Test
    @DisplayName("incrementOccurrences() should correctly handle multiple increments")
    void shouldIncrementMultipleTimes() {
        // given
        assertEquals(1, state.occurrences, "Initial occurrences should be 1");
        // when
        int increments = 5;
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        // then
        // initial 1 + number of increments
        int expected = 1 + increments;
        assertEquals(expected, state.occurrences, "Occurrences should reflect the number of increments performed");
    }

    @ParameterizedTest(name = "[{index}] initial={0} → expected={1}")
    @CsvSource({ // initialOccurrences, expectedAfterIncrement
    // case 1 – freshly created instance
    // case 2 – custom start value
    "0, 1", // Use the max int value to provoke overflow; expected is MIN_VALUE
    "5, 6", Integer.MAX_VALUE + ", " + Integer.MIN_VALUE })
    @DisplayName("incrementOccurrences() correctly increments from various initial values")
    void shouldIncrementFromVariousInitialValues(int initial, int expected) throws IllegalAccessException {
        // given: set the internal occurrences to the desired initial value
        occurrencesField.setInt(state, initial);
        assertEquals(initial, occurrencesField.getInt(state), "Pre‑condition: occurrences should be set to the initial value");
        // when
        state.incrementOccurrences();
        // then
        int actual = occurrencesField.getInt(state);
        assertEquals(expected, actual, () -> "After increment, occurrences should be " + expected + " (was " + initial + ")");
    }

    @Test
    @DisplayName("incrementOccurrences() must not modify the final char field 'c'")
    void shouldNotChangeCharField() throws IllegalAccessException {
        // given
        char original = cField.getChar(state);
        assertEquals('x', original, "Baseline char value should be 'x'");
        // when
        state.incrementOccurrences();
        // then
        char after = cField.getChar(state);
        assertEquals(original, after, "The char field 'c' must remain unchanged after increment");
    }

    @Test
    @DisplayName("Calling incrementOccurrences() on a null reference throws NullPointerException")
    void shouldThrowNPEWhenInstanceIsNull() {
        CharSequenceState nullState = null;
        assertThrows(NullPointerException.class, () -> nullState.incrementOccurrences(), "Invoking incrementOccurrences on null should raise NullPointerException");
    }
}
