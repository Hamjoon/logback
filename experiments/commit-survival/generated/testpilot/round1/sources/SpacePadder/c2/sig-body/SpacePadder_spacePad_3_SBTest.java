package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SpacePadder#spacePad(StringBuilder, int)}.
 * The method should append exactly {@code length} space characters to the supplied {@link StringBuilder}.
 */
public class SpacePadder_spacePad_3_SBTest {

    @Test
    public void testSpacePad() {
        // a set of representative lengths, covering the boundaries of the internal algorithm
        int[] lengths = new int[] {0, 1, 2, 3, 5, 7, 8, 15, 16, 31, 32, 33, 63, 64, 100, 128};

        for (int length : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, length);

            // the builder must contain exactly 'length' characters
            assertEquals("Incorrect total length for input " + length, length, sb.length());

            // every character must be a space (U+0020)
            for (int i = 0; i < sb.length(); i++) {
                assertEquals("Non‑space character at index " + i + " for input " + length,
                        ' ', sb.charAt(i));
            }

            // alternatively, using Hamcrest for a more expressive check
            assertThat("String should consist only of spaces for input " + length,
                    sb.toString(), Matchers.matchesPattern("^\\s*$"));
        }
    }
}
