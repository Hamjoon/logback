package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceStateTest {

    @Test
    public void testInitialState() {
        CharSequenceState state = new CharSequenceState('a');
        // Verify that the character is stored correctly
        assertEquals('a', state.c);
        // Verify that the initial occurrence count is 1
        assertEquals(1, state.occurrences);
    }

    @Test
    public void testIncrementOnce() {
        CharSequenceState state = new CharSequenceState('b');
        state.incrementOccurrences();
        assertEquals(2, state.occurrences);
    }

    @Test
    public void testMultipleIncrements() {
        CharSequenceState state = new CharSequenceState('c');
        int increments = 5;
        for (int i = 0; i < increments; i++) {
            state.incrementOccurrences();
        }
        // Initial count 1 + 5 increments = 6
        assertEquals(6, state.occurrences);
    }

    @Test
    public void testIndependenceBetweenInstances() {
        CharSequenceState state1 = new CharSequenceState('x');
        CharSequenceState state2 = new CharSequenceState('y');

        // Increment only state1
        state1.incrementOccurrences();
        state1.incrementOccurrences();

        // state1 should have 3 occurrences, state2 should remain at 1
        assertEquals(3, state1.occurrences);
        assertEquals(1, state2.occurrences);

        // Verify characters are independent as well
        assertEquals('x', state1.c);
        assertEquals('y', state2.c);
    }

    @Test
    public void testBoundaryCharValues() {
        // Minimum char value
        CharSequenceState minState = new CharSequenceState('\u0000');
        assertEquals('\u0000', minState.c);
        assertEquals(1, minState.occurrences);
        minState.incrementOccurrences();
        assertEquals(2, minState.occurrences);

        // Maximum char value
        CharSequenceState maxState = new CharSequenceState('\uFFFF');
        assertEquals('\uFFFF', maxState.c);
        assertEquals(1, maxState.occurrences);
        maxState.incrementOccurrences();
        maxState.incrementOccurrences();
        assertEquals(3, maxState.occurrences);
    }
}
