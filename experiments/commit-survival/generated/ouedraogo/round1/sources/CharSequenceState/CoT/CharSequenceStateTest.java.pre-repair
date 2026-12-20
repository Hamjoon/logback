package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link CharSequenceState}.
 */
public class CharSequenceStateTest {

    /** 
     * Test that the constructor correctly assigns the character and
     * initializes the occurrence count to 1.
     */
    @Test
    public void testConstructorInitializesFields() {
        char testChar = 'A';
        CharSequenceState state = new CharSequenceState(testChar);
        assertEquals("Character field should match constructor argument", testChar, state.c);
        assertEquals("Occurrences should start at 1", 1, state.occurrences);
    }

    /**
     * Edge‑case: use the null character (U+0000) as input.
     */
    @Test
    public void testConstructorWithNullChar() {
        char nullChar = '\0';
        CharSequenceState state = new CharSequenceState(nullChar);
        assertEquals("Character field should be the null char", nullChar, state.c);
        assertEquals("Occurrences should start at 1 even for null char", 1, state.occurrences);
    }

    /**
     * Edge‑case: use the maximum Unicode character (U+FFFF) as input.
     */
    @Test
    public void testConstructorWithMaxChar() {
        char maxChar = Character.MAX_VALUE; // '\uFFFF'
        CharSequenceState state = new CharSequenceState(maxChar);
        assertEquals("Character field should be the max char", maxChar, state.c);
        assertEquals("Occurrences should start at 1 even for max char", 1, state.occurrences);
    }

    /**
     * Verify that a single call to {@code incrementOccurrences()} increases the count by one.
     */
    @Test
    public void testSingleIncrement() {
        CharSequenceState state = new CharSequenceState('x');
        state.incrementOccurrences();
        assertEquals("Occurrences should be 2 after one increment", 2, state.occurrences);
    }

    /**
     * Verify that multiple calls correctly accumulate.
     */
    @Test
    public void testMultipleIncrements() {
        CharSequenceState state = new CharSequenceState('z');
        int increments = 5;
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        // initial 1 + 5 increments = 6
        assertEquals("Occurrences should reflect multiple increments", 1 + increments, state.occurrences);
    }
}
