package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Instance under test
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // 1. No formatting info – should return the plain string representation
        assertEquals("7", converter.convert(7));
        assertEquals("-42", converter.convert(-42));

        // 2. With formatting info that requires zero‑padding to a minimum width
        //    (e.g., min = 5). The max value is irrelevant for this test, left‑align = false,
        //    zeroPad = true to enable zero padding.
        FormatInfo fmt = new FormatInfo(5, Integer.MAX_VALUE, false, true);
        converter.setFormattingInfo(fmt);

        // Positive number, shorter than the minimum width → padded with leading zeros
        assertEquals("00007", converter.convert(7));

        // Negative number: the minus sign is part of the string length,
        // so only the digits are padded to reach the minimum width.
        // "-42" has length 3, so we need two leading zeros before the digits.
        assertEquals("-0042", converter.convert(-42));

        // Number whose string length already meets/exceeds the minimum → unchanged
        assertEquals("12345", converter.convert(12345));
    }
}
