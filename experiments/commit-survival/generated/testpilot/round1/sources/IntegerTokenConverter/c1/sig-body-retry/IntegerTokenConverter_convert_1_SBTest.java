package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Instance with no formatting info – should return the plain string representation
        IntegerTokenConverter converter = new IntegerTokenConverter();
        assertNull("FormattingInfo should be null by default", converter.getFormattingInfo());
        assertEquals("5", converter.convert(5));
        assertEquals("-12", converter.convert(-12));

        // Instance with a FormattingInfo that requires zero‑padding to a minimum width of 3
        // FormatInfo constructor: (min, max, leftAlign, zeroPad)
        FormatInfo fmtInfo = new FormatInfo(3, Integer.MAX_VALUE, false, true);
        converter.setFormattingInfo(fmtInfo);

        // Number shorter than the minimum width – should be left‑padded with zeros
        assertEquals("005", converter.convert(5));
        // Negative number: the sign is part of the string, padding applies to the digits only
        assertEquals("-05", converter.convert(-5));
        // Number equal to or longer than the minimum width – should be returned unchanged
        assertEquals("123", converter.convert(123));
        assertEquals("1234", converter.convert(1234));
    }
}
