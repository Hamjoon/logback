package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceState_incrementOccurrences_1_SBTest {

    @Test
    public void testIncrementOccurrences() {
        // Create a CharSequenceState with an arbitrary character
        CharSequenceState state = new CharSequenceState('s');

        // Initially the occurrence counter should be zero
        assertEquals("Initial occurrences should be zero", 0, state.getOccurrenceCount());

        // Increment once and verify the counter is 1
        state.incrementOccurrences();
        assertEquals("Occurrences should be one after first increment", 1, state.getOccurrenceCount());

        // Increment two more times and verify the counter is 3
        state.incrementOccurrences();
        state.incrementOccurrences();
        assertEquals("Occurrences should be three after three total increments", 3, state.getOccurrenceCount());
    }
}
