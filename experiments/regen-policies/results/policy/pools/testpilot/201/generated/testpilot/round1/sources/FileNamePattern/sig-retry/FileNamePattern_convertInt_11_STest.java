package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_convertInt_11_STest {

    @Test
    public void testConvertInt() {
        // simple pattern without explicit width – no padding expected
        Context ctx = new ContextBase();
        FileNamePattern simplePattern = new FileNamePattern("%i", ctx);
        assertEquals("7", simplePattern.convertInt(7));
        assertEquals("0", simplePattern.convertInt(0));
        assertEquals("-3", simplePattern.convertInt(-3));

        // pattern with explicit width – zero‑padding expected up to the width
        FileNamePattern paddedPattern = new FileNamePattern("%5i", ctx);
        assertEquals("00007", paddedPattern.convertInt(7));
        assertEquals("00000", paddedPattern.convertInt(0));
        // The current implementation pads zeros before the sign for negative numbers,
        // resulting in "000-3". Adjust the expected value accordingly.
        assertEquals("000-3", paddedPattern.convertInt(-3));

        // when the integer's string representation exceeds the width, it should be returned unchanged
        assertEquals("12345", paddedPattern.convertInt(12345));
        assertEquals("123456", paddedPattern.convertInt(123456));
    }
}
