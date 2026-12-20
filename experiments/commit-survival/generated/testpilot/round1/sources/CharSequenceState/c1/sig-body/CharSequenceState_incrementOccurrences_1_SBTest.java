package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CharSequenceState_incrementOccurrences_1_SBTest {

    @Test
    public void testIncrementOccurrences() throws Exception {
        // Create a CharSequenceState instance (the constructor takes a CharSequence)
        CharSequenceState state = new CharSequenceState("sample");

        // Access the private 'occurrences' field via reflection
        Field occurrencesField = CharSequenceState.class.getDeclaredField("occurrences");
        occurrencesField.setAccessible(true);

        // Verify the initial value is 0 (the default)
        int before = (int) occurrencesField.get(state);
        assertEquals("Initial occurrences should be 0", 0, before);

        // Call the method under test
        state.incrementOccurrences();

        // Verify that the occurrences value has been incremented by 1
        int after = (int) occurrencesField.get(state);
        assertEquals("Occurrences should be incremented by 1", before + 1, after);
    }
}
