package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceStateTest {

    @Test
    public void testConstructorInitializesFields() {
        CharSequenceState state = new CharSequenceState('a');
        // the character field is final and should equal the argument
        assertEquals('a', state.c);
        // occurrences must start at 1
        assertEquals(1, state.occurrences);
    }

    @Test
    public void testIncrementOccurrencesOnce() {
        CharSequenceState state = new CharSequenceState('b');
        state.incrementOccurrences();
        assertEquals(2, state.occurrences);
    }

    @Test
    public void testIncrementOccurrencesMultipleTimes() {
        CharSequenceState state = new CharSequenceState('c');
        for (int i = 0; i < 5; i++) {
            state.incrementOccurrences();
        }
        // initial 1 + 5 increments = 6
        assertEquals(6, state.occurrences);
    }

    @Test
    public void testVariousCharacterValues() {
        // Null character
        CharSequenceState nullCharState = new CharSequenceState('\0');
        assertEquals('\0', nullCharState.c);
        assertEquals(1, nullCharState.occurrences);
        nullCharState.incrementOccurrences();
        assertEquals(2, nullCharState.occurrences);

        // Newline character
        CharSequenceState newlineState = new CharSequenceState('\n');
        assertEquals('\n', newlineState.c);
        assertEquals(1, newlineState.occurrences);

        // Unicode character (Euro sign)
        CharSequenceState euroState = new CharSequenceState('\u20AC');
        assertEquals('\u20AC', euroState.c);
        assertEquals(1, euroState.occurrences);
    }

    @Test
    public void testOccurrencesAreIndependentBetweenInstances() {
        CharSequenceState state1 = new CharSequenceState('x');
        CharSequenceState state2 = new CharSequenceState('y');

        state1.incrementOccurrences(); // state1 -> 2
        state1.incrementOccurrences(); // state1 -> 3

        // state2 should remain untouched
        assertEquals(1, state2.occurrences);
        assertEquals('y', state2.c);
    }

    @Test
    public void testIncrementDoesNotAffectCharacterField() {
        CharSequenceState state = new CharSequenceState('z');
        char original = state.c;
        for (int i = 0; i < 10; i++) {
            state.incrementOccurrences();
        }
        assertEquals(original, state.c);
        assertEquals(11, state.occurrences); // 1 initial + 10 increments
    }
}
