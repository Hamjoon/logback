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
        // Arrange: create a CharSequenceState with a simple character.
        // The actual character value is irrelevant for the occurrences counter.
        CharSequenceState state = new CharSequenceState('s');

        // Act & Assert: the internal occurrences counter should start at 0.
        int initial = (int) getPrivateField(state, "occurrences");
        assertEquals("Initial occurrences should be 0", 0, initial);

        // Increment once and verify the counter increased by 1.
        state.incrementOccurrences();
        int afterFirst = (int) getPrivateField(state, "occurrences");
        assertEquals("Occurrences should be incremented to 1", initial + 1, afterFirst);

        // Increment a second time and verify the counter increased again.
        state.incrementOccurrences();
        int afterSecond = (int) getPrivateField(state, "occurrences");
        assertEquals("Occurrences should be incremented to 2", initial + 2, afterSecond);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
