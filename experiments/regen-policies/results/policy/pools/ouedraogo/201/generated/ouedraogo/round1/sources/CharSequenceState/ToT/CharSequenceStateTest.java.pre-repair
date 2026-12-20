package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharSequenceStateTest {

    /**
     * Verify that the constructor correctly assigns the character and
     * initializes the occurrence counter to 1.
     */
    @Test
    public void constructor_initializesFieldsCorrectly() {
        char testChar = 'x';
        CharSequenceState state = new CharSequenceState(testChar);

        // final field c should hold the supplied character
        assertEquals("Character should be initialized", testChar, state.c);
        // occurrences must start at 1
        assertEquals("Occurrences should start at 1", 1, state.occurrences);
    }

    /**
     * Ensure that a single call to incrementOccurrences() raises the count by one.
     */
    @Test
    public void incrementOccurrences_incrementsCount() {
        CharSequenceState state = new CharSequenceState('a');

        // first increment → 2
        state.incrementOccurrences();
        assertEquals(2, state.occurrences);

        // second increment → 3
        state.incrementOccurrences();
        assertEquals(3, state.occurrences);
    }

    /**
     * Repeatedly increment the counter and verify the final value.
     */
    @Test
    public void multipleIncrementsAccumulateCorrectly() {
        CharSequenceState state = new CharSequenceState('Z');

        // apply 10 increments
        for (int i = 0; i < 10; i++) {
            state.incrementOccurrences();
        }

        // initial 1 + 10 increments = 11
        assertThat(state.occurrences, is(11));
    }

    /**
     * Two different instances must keep independent state.
     */
    @Test
    public void stateIsIndependentForDifferentCharacters() {
        CharSequenceState stateA = new CharSequenceState('A');
        CharSequenceState stateB = new CharSequenceState('B');

        // Increment only stateA
        stateA.incrementOccurrences(); // 2
        stateA.incrementOccurrences(); // 3

        // Verify independence
        assertEquals(3, stateA.occurrences);
        assertEquals(1, stateB.occurrences);
        assertNotEquals(stateA.c, stateB.c);
    }

    /**
     * The class should accept any valid char, including Unicode symbols.
     */
    @Test
    public void constructorHandlesUnicodeCharacters() {
        char unicodeChar = '\u2603'; // Snowman
        CharSequenceState state = new CharSequenceState(unicodeChar);

        assertThat(state.c, is(unicodeChar));
        assertThat(state.occurrences, is(1));
    }
}
