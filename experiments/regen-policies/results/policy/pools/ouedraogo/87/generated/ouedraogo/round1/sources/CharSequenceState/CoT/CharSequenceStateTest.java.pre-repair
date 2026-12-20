package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link CharSequenceState}.
 *
 * The tests cover:
 * <ul>
 *   <li>Verification of the public constructor behaviour.</li>
 *   <li>Correct initialisation of fields.</li>
 *   <li>Normal increment behaviour of {@code incrementOccurrences()}.</li>
 *   <li>Edge‑case handling such as unusual characters and integer overflow.</li>
 * </ul>
 */
public class CharSequenceStateTest {

    // -----------------------------------------------------------------------
    //  List of public (or package‑visible) members extracted from CharSequenceState
    // -----------------------------------------------------------------------
    // 1. public CharSequenceState(char c)
    // 2. void incrementOccurrences()
    // -----------------------------------------------------------------------

    /**
     * Verify that the constructor stores the provided character and sets
     * {@code occurrences} to the initial value of 1.
     */
    @Test
    public void testConstructorInitialisesFields() {
        CharSequenceState state = new CharSequenceState('a');
        assertEquals("Character should be stored correctly", 'a', state.c);
        assertEquals("Occurrences should start at 1", 1, state.occurrences);
    }

    /**
     * Exercise the constructor with a range of characters, including edge
     * Unicode values and the null character.
     */
    @Test
    public void testConstructorWithVariousChars() {
        // Null character
        CharSequenceState nullCharState = new CharSequenceState('\0');
        assertEquals('\0', nullCharState.c);
        assertEquals(1, nullCharState.occurrences);

        // A typical ASCII character
        CharSequenceState asciiState = new CharSequenceState('Z');
        assertEquals('Z', asciiState.c);
        assertEquals(1, asciiState.occurrences);

        // A Unicode character outside the BMP (represented as a surrogate pair)
        // In Java a char holds a single UTF‑16 code unit, so we test a high surrogate.
        char highSurrogate = '\uD83D'; // First code unit of 😀 (U+1F600)
        CharSequenceState unicodeState = new CharSequenceState(highSurrogate);
        assertEquals(highSurrogate, unicodeState.c);
        assertEquals(1, unicodeState.occurrences);
    }

    /**
     * Verify that a single call to {@code incrementOccurrences()} increments the
     * counter from its initial value of 1 to 2.
     */
    @Test
    public void testSingleIncrement() {
        CharSequenceState state = new CharSequenceState('x');
        state.incrementOccurrences();
        assertEquals(2, state.occurrences);
    }

    /**
     * Verify that multiple calls correctly accumulate.
     */
    @Test
    public void testMultipleIncrements() {
        CharSequenceState state = new CharSequenceState('y');
        for (int i = 0; i < 5; i++) {
            state.incrementOccurrences();
        }
        // Initial 1 + 5 increments = 6
        assertEquals(6, state.occurrences);
    }

    /**
     * Edge case: integer overflow. By manually setting {@code occurrences} to
     * {@link Integer#MAX_VALUE} and then invoking {@code incrementOccurrences()},
     * we expect the field to wrap to {@link Integer#MIN_VALUE} (standard Java
     * overflow semantics).
     */
    @Test
    public void testIncrementOccurrencesOverflow() {
        CharSequenceState state = new CharSequenceState('z');

        // Directly set the field to Integer.MAX_VALUE – allowed because the test
        // resides in the same package.
        state.occurrences = Integer.MAX_VALUE;

        // Increment should cause overflow.
        state.incrementOccurrences();

        assertEquals("Overflow should wrap to Integer.MIN_VALUE",
                     Integer.MIN_VALUE, state.occurrences);
    }

    /**
     * Edge case: calling {@code incrementOccurrences()} when the counter is
     * already negative (e.g., after an overflow) should still increment
     * correctly.
     */
    @Test
    public void testIncrementWhenNegative() {
        CharSequenceState state = new CharSequenceState('w');
        state.occurrences = -10;
        state.incrementOccurrences();
        assertEquals(-9, state.occurrences);
    }
}
