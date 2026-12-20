package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SBDTest {

    @Test
    public void testSpacePad() {
        // Various lengths to cover the different branches of the algorithm
        int[] lengths = {0, 1, 2, 3, 5, 15, 16, 17, 31, 32, 33, 64, 100};

        for (int length : lengths) {
            // start with a known prefix to ensure we only append spaces
            String prefix = "PRE";
            StringBuilder sb = new StringBuilder(prefix);
            // invoke the method under test
            SpacePadder.spacePad(sb, length);

            // build the expected result: prefix followed by exactly 'length' spaces
            StringBuilder expected = new StringBuilder(prefix);
            for (int i = 0; i < length; i++) {
                expected.append(' ');
            }

            assertEquals("Failed for length = " + length, expected.toString(), sb.toString());
        }
    }
}
