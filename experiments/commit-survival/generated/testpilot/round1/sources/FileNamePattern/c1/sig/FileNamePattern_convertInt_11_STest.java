package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FileNamePattern#convertInt(int)}.
 */
public class FileNamePattern_convertInt_11_STest {

    @Test
    public void testConvertInt() {
        // a mock Context is sufficient – FileNamePattern does not use it for the conversion itself
        Context mockContext = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // 1) Pattern without any padding specification – the integer should be
        //    returned as‑is.
        // -----------------------------------------------------------------
        FileNamePattern noPadPattern = new FileNamePattern("log-%i.txt", mockContext);
        assertEquals("7",   noPadPattern.convertInt(7));
        assertEquals("42",  noPadPattern.convertInt(42));
        assertEquals("123", noPadPattern.convertInt(123));

        // -----------------------------------------------------------------
        // 2) Pattern with a width specifier (e.g. %5i) – the integer should be
        //    left‑padded with zeros to the requested width.
        // -----------------------------------------------------------------
        FileNamePattern paddedPattern = new FileNamePattern("log-%5i.txt", mockContext);
        assertEquals("00007", paddedPattern.convertInt(7));
        assertEquals("00042", paddedPattern.convertInt(42));
        assertEquals("00123", paddedPattern.convertInt(123));
        assertEquals("12345", paddedPattern.convertInt(12345)); // exactly the width, no extra padding
    }
}
