package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SBTest {

    @Test
    public void testSpacePad() {
        // Various lengths, including edge cases around the 32‑space block
        int[] lengths = {0, 1, 2, 3, 4, 5, 6, 7, 8, 15, 16, 31, 32, 33, 63, 64, 100, 128};

        for (int len : lengths) {
            // 1️⃣  Verify that a fresh StringBuilder receives exactly `len` spaces
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals("Incorrect total length for " + len + " spaces", len, sb.length());
            for (int i = 0; i < sb.length(); i++) {
                assertEquals("Non‑space character at index " + i + " for length " + len, ' ', sb.charAt(i));
            }

            // 2️⃣  Verify that existing content is preserved and spaces are appended correctly
            String prefix = "PRE";
            sb = new StringBuilder(prefix);
            SpacePadder.spacePad(sb, len);
            assertEquals("Incorrect combined length for prefix + " + len + " spaces",
                    prefix.length() + len, sb.length());
            // prefix part must stay unchanged
            assertEquals("Prefix corrupted for length " + len, prefix, sb.substring(0, prefix.length()));
            // appended part must be all spaces
            for (int i = prefix.length(); i < sb.length(); i++) {
                assertEquals("Non‑space character after prefix at index " + i + " for length " + len,
                        ' ', sb.charAt(i));
            }
        }
    }
}
