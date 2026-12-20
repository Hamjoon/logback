package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_1_STest {

    @Test
    public void testConvert() {
        // Create the converter with default settings
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // Default conversion – just the decimal representation
        assertEquals("0", converter.convert(0));
        assertEquals("-5", converter.convert(-5));
        assertEquals("12345", converter.convert(12345));

        // Now test the effect of a FormattingInfo (minimum width = 5, right‑aligned)
        // leftAlign = false (right‑aligned), truncate = false (no truncation)
        FormatInfo fmtInfo = new FormatInfo(5, Integer.MAX_VALUE, false, false);
        converter.setFormattingInfo(fmtInfo);

        // The result should be padded with spaces on the left to reach the minimum width
        assertEquals("   42", converter.convert(42));
        assertEquals("    7", converter.convert(7));
        // When the number already meets the minimum width, no padding is added
        assertEquals("12345", converter.convert(12345));
    }
}
