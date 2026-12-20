package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test that {@link CharSequenceState#incrementOccurrences()} correctly
 * increments the internal {@code occurrences} counter.
 *
 * The original test passed a {@code String} to the constructor, but the
 * current {@code CharSequenceState} implementation only provides a
 * constructor that accepts a single {@code char}.  Supplying a {@code char}
 * fixes the compilation error while preserving the intent of the test.
 */
public class CharSequenceState_incrementOccurrences_1_SBTest {

    @Test
    public void testIncrementOccurrences() throws Exception {
        // Create a CharSequenceState instance with a single character.
        // The specific character does not matter for this test.
        CharSequenceState state = new CharSequenceState('a');

        // Access the private 'occurrences' field via reflection.
        Field occurrencesField = CharSequenceState.class.getDeclaredField("occurrences");
        occurrencesField.setAccessible(true);
        int before = (int) occurrencesField.get(state);

        // Increment occurrences.
        state.incrementOccurrences();

        int after = (int) occurrencesField.get(state);

        // Verify that the value increased by exactly one.
        assertEquals("Occurrences should be incremented by one", before + 1, after);
    }
}
