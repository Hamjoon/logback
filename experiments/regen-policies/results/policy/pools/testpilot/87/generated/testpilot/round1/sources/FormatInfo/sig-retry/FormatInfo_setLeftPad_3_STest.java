package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setLeftPad_3_STest {

    @Test
    public void testSetLeftPad() {
        // Arrange: create a FormatInfo with a minimum length of 5 characters
        FormatInfo fi = new FormatInfo();
        fi.setMinLength(5);

        // Act & Assert: when left‑pad is true, padding is added on the left (right‑aligned)
        fi.setLeftPad(true);
        StringBuilder leftPadded = new StringBuilder();
        fi.format("a", leftPadded);
        assertEquals("    a", leftPadded.toString());

        // Act & Assert: when left‑pad is false, padding is added on the right (left‑aligned)
        fi.setLeftPad(false);
        StringBuilder rightPadded = new StringBuilder();
        fi.format("a", rightPadded);
        assertEquals("a    ", rightPadded.toString());
    }
}
