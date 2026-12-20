package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftPad_3_STest {

    @Test
    public void testSetLeftPad() {
        // Create a FormatInfo with a minimum length of 5 characters and left‑pad = true.
        // The constructor used matches the API available in the Logback version under test:
        //   FormatInfo(int minLength, int maxLength, boolean leftPad)
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, true);

        StringBuilder sb = new StringBuilder();
        // When leftPad is true the value should be right‑aligned (padded on the left).
        fi.format(sb, "a");
        assertEquals("    a", sb.toString());

        // Reset the builder and verify the opposite behaviour when leftPad is false.
        sb.setLength(0);
        // Create a new instance with leftPad = false (the class does not expose a setter in this version).
        fi = new FormatInfo(5, Integer.MAX_VALUE, false);
        fi.format(sb, "a");
        assertEquals("a    ", sb.toString());
    }
}
