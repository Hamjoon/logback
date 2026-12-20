package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharSequenceStateTest {

    /**
     * Verify that the constructor correctly stores the supplied character
     * and initializes the occurrence count to 1.
     */
    @Test
    public void testConstructorInitializesFields() {
        char testChar = 'X';
        CharSequenceState state = new CharSequenceState(testChar);

        // the character should be stored exactly as supplied
        assertEquals("Character stored incorrectly", testChar, state.c);

        // occurrences must start at 1
        assertEquals("Initial occurrences should be 1", 1, state.occurrences);
    }

    /**
     * Verify that the constructor works with the null character (U+0000)
     * and other edge Unicode values.
     */
    @Test
    public void testConstructorWithVariousChars() {
        char[] edgeChars = new char[] { '\u0000', '\u007F', '\u00A9', '\uFFFF' };
        for (char ch : edgeChars) {
            CharSequenceState state = new CharSequenceState(ch);
            assertEquals("Stored character does not match input for char: " + Integer.toHexString(ch), ch, state.c);
            assertEquals("Occurrences should start at 1 for char: " + Integer.toHexString(ch), 1, state.occurrences);
        }
    }

    /**
     * Verify that incrementOccurrences() correctly increments the counter.
     */
    @Test
    public void testIncrementOccurrencesOnce() {
        CharSequenceState state = new CharSequenceState('a');
        state.incrementOccurrences();
        assertEquals("Occurrences should be 2 after one increment", 2, state.occurrences);
    }

    /**
     * Verify that multiple calls to incrementOccurrences() correctly accumulate.
     */
    @Test
    public void testIncrementOccurrencesMultipleTimes() {
        CharSequenceState state = new CharSequenceState('b');
        int increments = 5;
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        // initial 1 + 5 increments = 6
        assertEquals("Occurrences should be 6 after five increments", 6, state.occurrences);
    }

    /**
     * Ensure that two distinct CharSequenceState instances maintain independent state.
     */
    @Test
    public void testMultipleInstancesIndependence() {
        CharSequenceState state1 = new CharSequenceState('c');
        CharSequenceState state2 = new CharSequenceState('d');

        // Increment state1 three times
        state1.incrementOccurrences();
        state1.incrementOccurrences();
        state1.incrementOccurrences();

        // Increment state2 once
        state2.incrementOccurrences();

        assertEquals("State1 occurrences should be 4", 4, state1.occurrences);
        assertEquals("State2 occurrences should be 2", 2, state2.occurrences);

        // Verify characters remain unchanged
        assertEquals('c', state1.c);
        assertEquals('d', state2.c);
    }

    /**
     * Verify that the final field `c` cannot be altered after construction.
     * This is a compile‑time guarantee; the test simply confirms the stored value remains constant.
     */
    @Test
    public void testFinalCharImmutability() {
        CharSequenceState state = new CharSequenceState('e');
        // Attempting to assign to state.c would be a compilation error,
        // so we just assert the value stays the same after operations.
        state.incrementOccurrences();
        state.incrementOccurrences();
        assertEquals("Final char should remain unchanged after increments", 'e', state.c);
    }

    /**
     * Use Hamcrest matcher to demonstrate alternative assertion style.
     */
    @Test
    public void testOccurrencesWithHamcrest() {
        CharSequenceState state = new CharSequenceState('z');
        state.incrementOccurrences(); // now 2
        assertThat("Occurrences should be greater than 1", state.occurrences, greaterThan(1));
        assertThat(state.occurrences, is(2));
    }
}
