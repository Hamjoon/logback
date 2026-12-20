package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class IntegerTokenConverter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Create the converter instance
        IntegerTokenConverter converter = new IntegerTokenConverter();

        // 1. Without any formatting info – should return the plain integer string
        String plain = converter.convert(7);
        assertEquals("7", plain);

        // 2. With a formatting info that requires a minimum width of 5.
        //    The converter should left‑pad with zeros to reach the required width.
        //    Use the two‑argument constructor (min, max) – the third/ fourth
        //    arguments are not needed for this test.
        FormatInfo fmtInfo = new FormatInfo(5, Integer.MAX_VALUE);
        converter.setFormattingInfo(fmtInfo);

        String padded = converter.convert(7);
        assertEquals("00007", padded);

        // Verify that a number already meeting the minimum width is unchanged
        String alreadyWide = converter.convert(12345);
        assertEquals("12345", alreadyWide);
    }
}
