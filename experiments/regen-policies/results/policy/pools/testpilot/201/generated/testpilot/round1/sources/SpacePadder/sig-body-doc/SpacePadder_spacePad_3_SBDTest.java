package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SBDTest {

    /**
     * Verifies that {@link SpacePadder#spacePad(StringBuilder, int)} appends exactly the
     * requested number of space characters, regardless of the initial content of the
     * {@link StringBuilder} and for a variety of lengths that exercise the different
     * branches of the implementation (bit‑wise handling and the 32‑character loop).
     */
    @Test
    public void testSpacePad() {
        // a prefix to ensure we are not starting from an empty StringBuilder
        final String prefix = "PRE";

        // lengths that cover all interesting code paths
        int[] lengths = new int[] {
                0,   // nothing should be added
                1,   // smallest non‑zero
                2,   // power of two
                3,   // combination of 1+2
                5,   // 4+1
                16,  // highest single‑bit before the 32‑loop
                31,  // all bits 0‑4 set (1+2+4+8+16)
                32,  // exactly one 32‑block
                33,  // 32 + 1
                64,  // two 32‑blocks
                70   // 32+32+4+2 (tests loop + bit handling)
        };

        for (int len : lengths) {
            StringBuilder sb = new StringBuilder(prefix);
            SpacePadder.spacePad(sb, len);

            // expected result = prefix + len spaces
            StringBuilder expected = new StringBuilder(prefix);
            for (int i = 0; i < len; i++) {
                expected.append(' ');
            }

            assertEquals(
                    "Failed for length = " + len,
                    expected.toString(),
                    sb.toString()
            );
        }
    }
}
