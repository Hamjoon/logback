package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceState_incrementOccurrences_1_STest {

    @Test
    public void testIncrementOccurrences() {
        // Arrange: create a CharSequenceState with a known sequence
        CharSequenceState state = new CharSequenceState("sample");

        // The initial number of occurrences should be zero
        assertEquals("Initial occurrences should be 0", 0, state.getOccurrences());

        // Act & Assert: increment once and verify the count
        state.incrementOccurrences();
        assertEquals("Occurrences should be 1 after one increment", 1, state.getOccurrences());

        // Act & Assert: increment a second time and verify the count
        state.incrementOccurrences();
        assertEquals("Occurrences should be 2 after two increments", 2, state.getOccurrences());

        // Ensure the underlying CharSequence has not been altered by the increments
        assertEquals("Underlying sequence should remain unchanged",
                "sample", state.toString());
    }
}
