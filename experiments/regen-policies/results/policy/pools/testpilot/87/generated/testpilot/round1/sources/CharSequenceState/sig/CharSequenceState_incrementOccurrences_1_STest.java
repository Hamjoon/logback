package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceState;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link CharSequenceState#incrementOccurrences()}.
 */
public class CharSequenceState_incrementOccurrences_1_STest {

    @Test
    public void testIncrementOccurrences() throws Exception {
        // Create an instance using the no‑arg constructor (available in Logback's CharSequenceState)
        CharSequenceState state = new CharSequenceState();

        // Access the private 'occurrences' field via reflection
        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        occField.setAccessible(true);

        // Record the initial value (should be 0 for a fresh instance)
        int before = (int) occField.get(state);
        assertEquals("Initial occurrences should be 0", 0, before);

        // Call the method under test
        state.incrementOccurrences();

        // Verify that the field has been incremented by exactly one
        int afterFirst = (int) occField.get(state);
        assertEquals("Occurrences should be incremented by 1", before + 1, afterFirst);

        // Call it a second time to ensure cumulative behaviour
        state.incrementOccurrences();
        int afterSecond = (int) occField.get(state);
        assertEquals("Occurrences should be incremented cumulatively", before + 2, afterSecond);
    }
}
