package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CharSequenceState_incrementOccurrences_1_SBTest {

    @Test
    public void testIncrementOccurrences() throws Exception {
        // Create an instance of CharSequenceState (uses the default constructor)
        CharSequenceState state = new CharSequenceState();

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
