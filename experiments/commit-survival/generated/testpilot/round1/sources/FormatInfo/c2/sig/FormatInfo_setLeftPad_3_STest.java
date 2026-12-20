package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftPad_3_STest {

    @Test
    public void testSetLeftPad() {
        // Create a FormatInfo with a minimum length of 5 characters.
        FormatInfo fi = new FormatInfo();
        fi.setMinLength(5);

        // When leftPad is true the value should be right‑aligned (padded on the left).
        fi.setLeftPad(true);
        StringBuilder sb = new StringBuilder();
        fi.format(sb, "a");
        assertEquals("    a", sb.toString());

        // Reset the builder and verify the opposite behaviour when leftPad is false.
        sb.setLength(0);
        fi.setLeftPad(false);
        fi.format(sb, "a");
        assertEquals("a    ", sb.toString());
    }
}
