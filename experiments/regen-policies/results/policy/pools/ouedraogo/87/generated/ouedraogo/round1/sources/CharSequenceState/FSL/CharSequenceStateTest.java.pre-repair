package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link CharSequenceState}.
 */
public class CharSequenceStateTest {

    @Test
    public void testConstructorInitializesFields() {
        // arrange
        char testChar = 'a';

        // act
        CharSequenceState state = new CharSequenceState(testChar);

        // assert
        assertEquals("The stored character should match the constructor argument.", testChar, state.c);
        assertEquals("Occurrences should start at 1.", 1, state.occurrences);
    }

    @Test
    public void testIncrementOccurrencesOnce() {
        CharSequenceState state = new CharSequenceState('b');
        state.incrementOccurrences();

        assertEquals("After a single increment, occurrences should be 2.", 2, state.occurrences);
        assertEquals("The character should remain unchanged after increment.", 'b', state.c);
    }

    @Test
    public void testIncrementOccurrencesMultipleTimes() {
        CharSequenceState state = new CharSequenceState('c');

        // increment 5 times
        for (int i = 0; i < 5; i++) {
            state.incrementOccurrences();
        }

        // initial 1 + 5 increments = 6
        assertEquals("After five increments, occurrences should be 6.", 6, state.occurrences);
    }

    @Test
    public void testMultipleInstancesMaintainIndependentState() {
        CharSequenceState state1 = new CharSequenceState('x');
        CharSequenceState state2 = new CharSequenceState('y');

        // modify only state1
        state1.incrementOccurrences(); // now 2
        state1.incrementOccurrences(); // now 3

        // state2 should remain untouched
        assertEquals("State1 occurrences should be 3 after two increments.", 3, state1.occurrences);
        assertEquals("State2 occurrences should remain 1.", 1, state2.occurrences);
        assertEquals("State1 character should be 'x'.", 'x', state1.c);
        assertEquals("State2 character should be 'y'.", 'y', state2.c);
    }

    @Test
    public void testConstructorWithSpecialCharacters() {
        // Test with a whitespace character
        CharSequenceState spaceState = new CharSequenceState(' ');
        assertEquals(' ', spaceState.c);
        assertEquals(1, spaceState.occurrences);

        // Test with a newline character
        CharSequenceState newlineState = new CharSequenceState('\n');
        assertEquals('\n', newlineState.c);
        assertEquals(1, newlineState.occurrences);

        // Test with the null character
        CharSequenceState nullCharState = new CharSequenceState('\0');
        assertEquals('\0', nullCharState.c);
        assertEquals(1, nullCharState.occurrences);
    }
}
