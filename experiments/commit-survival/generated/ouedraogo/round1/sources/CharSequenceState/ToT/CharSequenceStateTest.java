package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharSequenceStateTest {

    /**
     * Verify that the constructor correctly stores the supplied character
     * and initializes the occurrence count to 1.
     */
    @Test
    public void testConstructorInitializesFields() {
        char testChar = 'a';
        CharSequenceState state = new CharSequenceState(testChar);

        // The character field is final and must equal the supplied value
        assertEquals("Character should be stored unchanged", testChar, state.c);

        // Occurrences must start at 1 (not 0)
        assertEquals("Occurrences should be initialized to 1", 1, state.occurrences);
    }

    /**
     * Increment the occurrence count once and verify that it becomes 2.
     */
    @Test
    public void testIncrementOccurrencesOnce() {
        CharSequenceState state = new CharSequenceState('b');
        assertEquals(1, state.occurrences);

        state.incrementOccurrences();

        assertEquals("Occurrences should be incremented to 2", 2, state.occurrences);
    }

    /**
     * Increment the occurrence count multiple times and verify the final count.
     */
    @Test
    public void testIncrementOccurrencesMultipleTimes() {
        CharSequenceState state = new CharSequenceState('c');

        // Increment 5 times; expected final count = 1 (initial) + 5 = 6
        for (int i = 0; i < 5; i++) {
            state.incrementOccurrences();
        }

        assertEquals("Occurrences should reflect multiple increments", 6, state.occurrences);
    }

    /**
     * Ensure that two separate instances maintain independent state.
     */
    @Test
    public void testInstancesAreIndependent() {
        CharSequenceState first = new CharSequenceState('x');
        CharSequenceState second = new CharSequenceState('y');

        // Increment only the first instance
        first.incrementOccurrences();
        first.incrementOccurrences(); // now 3

        // Verify independent counts
        assertEquals("First instance should have 3 occurrences", 3, first.occurrences);
        assertEquals("Second instance should remain at initial count 1", 1, second.occurrences);
    }

    /**
     * Test that the class correctly handles edge‑case characters such as the
     * null character, a high Unicode code point, and a whitespace character.
     */
    @Test
    public void testConstructorWithEdgeCaseCharacters() {
        // Null character
        CharSequenceState nullCharState = new CharSequenceState('\0');
        assertEquals('\0', nullCharState.c);
        assertEquals(1, nullCharState.occurrences);

        // High Unicode character (emoji)
        char emoji = '\uD83D'; // a surrogate part of an emoji; using a single char is still valid
        CharSequenceState unicodeState = new CharSequenceState(emoji);
        assertEquals(emoji, unicodeState.c);
        assertEquals(1, unicodeState.occurrences);

        // Whitespace character
        CharSequenceState spaceState = new CharSequenceState(' ');
        assertEquals(' ', spaceState.c);
        assertEquals(1, spaceState.occurrences);
    }

    /**
     * Verify that calling incrementOccurrences does not affect the stored character.
     */
    @Test
    public void testIncrementDoesNotChangeCharacter() {
        char original = 'z';
        CharSequenceState state = new CharSequenceState(original);
        state.incrementOccurrences();
        state.incrementOccurrences();

        // The character field must remain unchanged
        assertEquals("Character should remain unchanged after increments", original, state.c);
    }

    /**
     * Using Hamcrest matchers to assert that the occurrence field is greater than zero.
     */
    @Test
    public void testOccurrencesIsPositiveUsingHamcrest() {
        CharSequenceState state = new CharSequenceState('p');
        assertThat("Occurrences should be positive initially", state.occurrences, greaterThan(0));

        state.incrementOccurrences();
        assertThat("Occurrences should remain positive after increment", state.occurrences, greaterThan(0));
    }
}
