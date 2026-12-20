package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SBDTest {

    @Test
    public void testSpacePadVariousLengths() {
        // Prefix to ensure the method appends rather than overwrites
        final String prefix = "PRE";

        // Test a collection of lengths covering edge cases and typical values
        int[] lengths = {0, 1, 2, 3, 5, 15, 31, 32, 33, 63, 64, 100};

        for (int length : lengths) {
            StringBuilder sb = new StringBuilder(prefix);
            // invoke the method under test
            SpacePadder.spacePad(sb, length);

            // Build the expected result: prefix followed by exactly 'length' spaces
            StringBuilder expected = new StringBuilder(prefix);
            for (int i = 0; i < length; i++) {
                expected.append(' ');
            }

            assertEquals("Failed for length = " + length, expected.toString(), sb.toString());
        }
    }
}
