package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SBTest {

    @Test
    public void testSpacePad() {
        // a set of lengths that exercise the different branches of the algorithm
        int[] lengths = {0, 1, 2, 3, 5, 7, 15, 16, 31, 32, 33, 45, 64, 100};

        for (int len : lengths) {
            StringBuilder sb = new StringBuilder("pre"); // start with known content
            SpacePadder.spacePad(sb, len);

            // Expected total length = original prefix length + padded spaces
            int expectedTotal = "pre".length() + len;
            assertEquals("Total length mismatch for length " + len, expectedTotal, sb.length());

            // Verify that the newly appended characters are all spaces
            for (int i = "pre".length(); i < sb.length(); i++) {
                assertEquals("Non‑space character at index " + i + " for length " + len,
                        ' ', sb.charAt(i));
            }
        }
    }
}
