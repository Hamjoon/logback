package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link CharSequenceState#incrementOccurrences()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>The constructor used a {@code String} argument while the available constructor
 *       expects a {@code char[]} buffer together with start/end indices.</li>
 *   <li>The class does not expose a public {@code getOccurrences()} method in the
 *       version under test, so the test could not compile.</li>
 * </ul>
 *
 * This version creates the {@code CharSequenceState} using the proper constructor
 * and accesses the internal {@code occurrences} field via reflection (the test
 * resides in the same package, so the field is at least package‑private).
 */
public class CharSequenceState_incrementOccurrences_1_STest {

    /**
     * Helper that reads the {@code occurrences} field from a {@link CharSequenceState}
     * instance via reflection.
     */
    private static int getOccurrencesViaReflection(CharSequenceState state) {
        try {
            Field f = CharSequenceState.class.getDeclaredField("occurrences");
            f.setAccessible(true);
            return f.getInt(state);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access occurrences field", e);
        }
    }

    @Test
    public void testIncrementOccurrences() {
        // Arrange: create a CharSequenceState with a known sequence.
        // The public constructor in this version expects a char buffer,
        // a start index and an end index (exclusive).
        String text = "sample";
        CharSequenceState state = new CharSequenceState(text.toCharArray(), 0, text.length());

        // The initial number of occurrences should be zero.
        assertEquals("Initial occurrences should be 0", 0, getOccurrencesViaReflection(state));

        // Act & Assert: increment once and verify the count.
        state.incrementOccurrences();
        assertEquals("Occurrences should be 1 after one increment", 1,
                getOccurrencesViaReflection(state));

        // Act & Assert: increment a second time and verify the count.
        state.incrementOccurrences();
        assertEquals("Occurrences should be 2 after two increments", 2,
                getOccurrencesViaReflection(state));

        // Ensure the underlying CharSequence has not been altered by the increments.
        assertEquals("Underlying sequence should remain unchanged", "sample", state.toString());
    }
}
