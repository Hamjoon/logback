package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CharSequenceState_incrementOccurrences_1_SBTest {

    @Test
    public void testIncrementOccurrences() throws Exception {
        // CharSequenceState requires a character for its constructor.
        // Use a dummy character (e.g., 'a') – the actual value is irrelevant for this test.
        CharSequenceState state = new CharSequenceState('a');

        // Access the private 'occurrences' field via reflection
        Field occurrencesField = CharSequenceState.class.getDeclaredField("occurrences");
        occurrencesField.setAccessible(true);

        // Initialise the field to a known value
        occurrencesField.setInt(state, 10);

        // First increment
        state.incrementOccurrences();
        int afterFirst = occurrencesField.getInt(state);
        assertEquals("Occurrences should be incremented by 1", 11, afterFirst);

        // Second increment
        state.incrementOccurrences();
        int afterSecond = occurrencesField.getInt(state);
        assertEquals("Occurrences should be incremented by 1 again", 12, afterSecond);
    }
}
