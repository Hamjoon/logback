package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SBDTest {

    @Test
    public void testSpacePad() {
        // Various lengths to exercise the different branches of the implementation
        int[] lengths = new int[] {0, 1, 2, 3, 5, 31, 32, 33, 63, 64, 100};

        for (int length : lengths) {
            StringBuilder sb = new StringBuilder("PREFIX");
            // invoke the method under test
            SpacePadder.spacePad(sb, length);

            // Expected total length = original prefix length + padding length
            int expectedTotalLength = "PREFIX".length() + length;
            assertEquals("Total length mismatch for length=" + length,
                    expectedTotalLength, sb.length());

            // Verify that the prefix is unchanged
            assertEquals("PREFIX", sb.substring(0, "PREFIX".length()));

            // Verify that the padding consists solely of spaces
            String padding = sb.substring("PREFIX".length());
            assertEquals("Padding length mismatch for length=" + length,
                    length, padding.length());
            for (int i = 0; i < padding.length(); i++) {
                assertEquals("Non‑space character found at index " + i + " for length=" + length,
                        ' ', padding.charAt(i));
            }
        }
    }
}
