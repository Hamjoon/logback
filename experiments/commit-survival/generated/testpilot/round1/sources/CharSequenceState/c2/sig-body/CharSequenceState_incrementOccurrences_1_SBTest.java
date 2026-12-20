package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CharSequenceState_incrementOccurrences_1_SBTest {

    @Test
    public void testIncrementOccurrences() throws Exception {
        // Create a CharSequenceState instance with an empty CharSequence
        CharSequenceState state = new CharSequenceState("");

        // Access the private 'occurrences' field via reflection
        Field occurrencesField = CharSequenceState.class.getDeclaredField("occurrences");
        occurrencesField.setAccessible(true);
        int before = (int) occurrencesField.get(state);

        // Increment occurrences
        state.incrementOccurrences();

        int after = (int) occurrencesField.get(state);

        // Verify that the value increased by exactly one
        assertEquals("Occurrences should be incremented by one", before + 1, after);
    }
}
