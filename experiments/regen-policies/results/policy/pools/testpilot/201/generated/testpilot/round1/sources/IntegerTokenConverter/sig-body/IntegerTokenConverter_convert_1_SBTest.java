package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Instance without any formatting info – should return the plain string representation
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertEquals("7", converter.convert(7));

        // Set a formatting info that requires a minimum width of 5 characters.
        // The converter should left‑pad with zeros to satisfy the minimum width.
        FormatInfo fmt = new FormatInfo(5, Integer.MAX_VALUE, false);
        converter.setFormattingInfo(fmt);
        assertEquals("00012", converter.convert(12));
    }
}
