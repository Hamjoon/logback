package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link CharSequenceState#incrementOccurrences()}.
 */
public class CharSequenceState_incrementOccurrences_1_STest {

    @Test
    public void testIncrementOccurrences() throws Exception {
        // Arrange: create a fresh CharSequenceState. The constructor requires an initial char.
        CharSequenceState state = new CharSequenceState('x');

        // Use reflection to obtain the private 'occurrences' field (no public getter is provided).
        Field occField = CharSequenceState.class.getDeclaredField("occurrences");
        occField.setAccessible(true);

        // Assert initial state (should be zero)
        assertEquals("Initial occurrences should be 0", 0, occField.getInt(state));

        // Act: increment once and verify
        state.incrementOccurrences();
        assertEquals("Occurrences should be 1 after one increment", 1, occField.getInt(state));

        // Act: increment a second time and verify
        state.incrementOccurrences();
        assertEquals("Occurrences should be 2 after two increments", 2, occField.getInt(state));

        // Act: increment a third time and verify
        state.incrementOccurrences();
        assertEquals("Occurrences should be 3 after three increments", 3, occField.getInt(state));
    }
}
